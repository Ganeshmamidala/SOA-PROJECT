output "ec2_public_ip" {
  description = "Public IP address of the deployed ResolveNow instance"
  value       = aws_instance.app_server.public_ip
}

output "api_gateway_url" {
  description = "Public API Gateway entry point"
  value       = "http://${aws_instance.app_server.public_ip}:8000"
}

output "eureka_dashboard_url" {
  description = "Public Eureka Service Discovery Dashboard"
  value       = "http://${aws_instance.app_server.public_ip}:8761"
}
