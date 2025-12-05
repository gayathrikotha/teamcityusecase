#!/usr/bin/env bash
set -euo pipefail

echo "===== Terraform version ====="
terraform version

cd infra

echo "===== Terraform init (S3 backend) ====="
terraform init -input=false

echo "===== Terraform plan ====="
terraform plan \
  -var "aws_region=${AWS_DEFAULT_REGION:-ap-south-1}" \
  -var "project_name=${TF_PROJECT_NAME:-teamcity-angular}" \
  -var "ecr_repository_name=${TF_ECR_REPOSITORY_NAME:-teamcity-angular-app}" \
  -out=tfplan \
  -input=false

echo "===== Terraform apply ====="
terraform apply -input=false -auto-approve tfplan

echo "===== Terraform outputs ====="
terraform output
