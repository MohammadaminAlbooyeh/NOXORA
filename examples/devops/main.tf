terraform {
  required_version = ">= 1.6"
}

variable "region" {
  type    = string
  default = "eu-central-1"
}

output "region" {
  value = var.region
}
