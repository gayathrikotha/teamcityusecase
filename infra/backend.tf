terraform {
  backend "s3" {
    bucket         = "teamcity-tfstate-bucket"    # <- your S3 bucket name
    key            = "teamcity-demo/terraform.tfstate"
    region         = "ap-south-1"
    encrypt        = true
    //dynamodb_table = "tf-locks"               # <- your DynamoDB table
  }
}
