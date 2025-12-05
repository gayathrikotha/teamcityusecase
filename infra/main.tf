resource "aws_ecr_repository" "angular_app" {
  name = var.ecr_repository_name

  image_scanning_configuration {
    scan_on_push = true
  }

  encryption_configuration {
    encryption_type = "AES256"
  }

  tags = {
    Project = var.project_name
    Name    = "${var.project_name}-ecr"
  }
}

# Optional: lifecycle policy (keep only last 10 images)
resource "aws_ecr_lifecycle_policy" "angular_app_policy" {
  repository = aws_ecr_repository.angular_app.name

  policy = <<EOF
{
  "rules": [
    {
      "rulePriority": 1,
      "description": "Keep last 10 images",
      "selection": {
        "tagStatus": "any",
        "countType": "imageCountMoreThan",
        "countNumber": 10
      },
      "action": {
        "type": "expire"
      }
    }
  ]
}
EOF
}
