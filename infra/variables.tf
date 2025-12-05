variable "aws_region" {
  description = "AWS region"
  type        = string
  default     = "ap-south-1" # Mumbai
}

variable "project_name" {
  description = "Prefix for resource names"
  type        = string
  default     = "teamcity-angular"
}

variable "ecr_repository_name" {
  description = "ECR repository name (without account/region prefix)"
  type        = string
  default     = "teamcity-angular-app"
}
