output "ecr_repository_url" {
  description = "ECR repository URL for AngularJS app"
  value       = aws_ecr_repository.angular_app.repository_url
}

output "ecr_repository_name" {
  description = "ECR repository name"
  value       = aws_ecr_repository.angular_app.name
}
