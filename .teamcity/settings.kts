import jetbrains.buildServer.configs.kotlin.*
import jetbrains.buildServer.configs.kotlin.buildSteps.script
import jetbrains.buildServer.configs.kotlin.buildTypes.BuildType
import jetbrains.buildServer.configs.kotlin.vcs.GitVcsRoot

version = "2024.03"

project {

    // VCS Root
    val gitRoot = GitVcsRoot {
        id("TeamCityUsecaseRepo")
        name = "TeamCity Usecase Repo"
        url = "https://github.com/gayathrikotha/teamcityusecase.git"   // <-- CHANGE THIS TO YOUR REPO URL
        branch = "refs/heads/main"
    }

    vcsRoot(gitRoot)

    // Build Configuration
    buildType(TerraformAndDockerEcrBuild(gitRoot))
}

// ------------------ BUILD PIPELINE ------------------

class TerraformAndDockerEcrBuild(
    private val gitRoot: GitVcsRoot
) : BuildType({

    id("Terraform_Docker_ECR")
    name = "Terraform Apply + Docker Build and Push to ECR"

    vcs {
        root(gitRoot)
    }

    // ------------ Parameters (values stored in UI) ------------

    params {
        param("env.AWS_ACCESS_KEY_ID", "%AWS_ACCESS_KEY_ID%")        // Set in UI
        param("env.AWS_SECRET_ACCESS_KEY", "%AWS_SECRET_ACCESS_KEY%") // Set in UI
        param("env.AWS_DEFAULT_REGION", "ap-south-1")                 // Change if needed
        param("env.AWS_ACCOUNT_ID", "%AWS_ACCOUNT_ID%")               // Set in UI

        param("env.IMAGE_NAME", "angular-app")
        param("env.TF_PROJECT_NAME", "teamcity-angular")
        param("env.TF_ECR_REPOSITORY_NAME", "teamcity-angular-app")
    }

    // ------------------ BUILD STEPS ------------------

    steps {

        // STEP 1: Terraform init + plan
        script {
            name = "Terraform init & plan"
            workingDir = "infra"
            scriptContent = """
                set -e

                terraform init -input=false

                terraform plan \
                  -var "aws_region=${'$'}{AWS_DEFAULT_REGION}" \
                  -var "project_name=${'$'}{TF_PROJECT_NAME}" \
                  -var "ecr_repository_name=${'$'}{TF_ECR_REPOSITORY_NAME}" \
                  -out=tfplan \
                  -input=false
            """.trimIndent()
        }

        // STEP 2: Terraform apply
        script {
            name = "Terraform apply"
            workingDir = "infra"
            scriptContent = """
                set -e
                terraform apply -input=false -auto-approve tfplan
            """.trimIndent()
        }

        // STEP 3: Fetch ECR repo URL from terraform output
        script {
            name = "Export ECR repository URL"
            workingDir = "infra"
            scriptContent = """
                set -e

                ECR_REPO_URL=$(terraform output -raw ecr_repository_url)
                echo "ECR repository URL is: ${'$'}ECR_REPO_URL"

                # Pass URL to TeamCity env for next build steps
                echo "##teamcity[setParameter name='env.ECR_REPOSITORY_URL' value='${'$'}ECR_REPO_URL']"
            """.trimIndent()
        }

        // STEP 4: Docker build — AngularJS app
        script {
            name = "Docker build (Angular App)"
            workingDir = "app"
            scriptContent = """
                set -e

                TAG="%build.number%"
                docker build -t ${'$'}IMAGE_NAME:${'$'}TAG .
            """.trimIndent()
        }

        // STEP 5: Docker login & push to ECR
        script {
            name = "Docker push to AWS ECR"
            workingDir = "app"
            scriptContent = """
                set -e

                TAG="%build.number%"
                AWS_ACCOUNT_ID="${'$'}AWS_ACCOUNT_ID"
                REGION="${'$'}AWS_DEFAULT_REGION"
                IMAGE="${'$'}IMAGE_NAME"
                REPO_URL="${'$'}ECR_REPOSITORY_URL"

                # Login to AWS ECR
                aws ecr get-login-password --region ${'$'}REGION | docker login --username AWS --password-stdin ${'$'}AWS_ACCOUNT_ID.dkr.ecr.${'$'}REGION.amazonaws.com

                # Tag and push
                docker tag ${'$'}IMAGE:${'$'}TAG ${'$'}REPO_URL:${'$'}TAG
                docker push ${'$'}REPO_URL:${'$'}TAG

                echo "Docker image pushed to: ${'$'}REPO_URL:${'$'}TAG"
            """.trimIndent()
        }
    }
})
