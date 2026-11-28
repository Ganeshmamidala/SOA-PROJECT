terraform {
  required_version = ">= 1.5.0"
  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 5.0"
    }
  }
}

provider "aws" {
  region = var.aws_region
}

# ==============================================================================
# VPC & NETWORKING
# ==============================================================================

resource "aws_vpc" "resolvenow_vpc" {
  cidr_block           = var.vpc_cidr
  enable_dns_hostnames = true
  enable_dns_support   = true

  tags = {
    Name        = "resolvenow-vpc"
    Environment = var.environment
    Project     = "ResolveNow"
  }
}

resource "aws_subnet" "public_subnet" {
  vpc_id                  = aws_vpc.resolvenow_vpc.id
  cidr_block              = var.subnet_cidr
  map_public_ip_on_launch = true
  availability_zone       = "${var.aws_region}a"

  tags = {
    Name        = "resolvenow-public-subnet"
    Environment = var.environment
  }
}

resource "aws_internet_gateway" "igw" {
  vpc_id = aws_vpc.resolvenow_vpc.id

  tags = {
    Name = "resolvenow-igw"
  }
}

resource "aws_route_table" "public_rt" {
  vpc_id = aws_vpc.resolvenow_vpc.id

  route {
    cidr_block = "0.0.0.0/0"
    gateway_id = aws_internet_gateway.igw.id
  }

  tags = {
    Name = "resolvenow-public-rt"
  }
}

resource "aws_route_table_association" "public_rta" {
  subnet_id      = aws_subnet.public_subnet.id
  route_table_id = aws_route_table.public_rt.id
}

# ==============================================================================
# SECURITY GROUP
# ==============================================================================

resource "aws_security_group" "microservices_sg" {
  name        = "resolvenow-sg"
  description = "Security group for ResolveNow Microservices Stack"
  vpc_id      = aws_vpc.resolvenow_vpc.id

  # SSH
  ingress {
    from_port   = 22
    to_port     = 22
    protocol    = "tcp"
    cidr_blocks = ["0.0.0.0/0"]
  }

  # API Gateway (Port 8000)
  ingress {
    from_port   = 8000
    to_port     = 8000
    protocol    = "tcp"
    cidr_blocks = ["0.0.0.0/0"]
  }

  # Eureka Server (Port 8761)
  ingress {
    from_port   = 8761
    to_port     = 8761
    protocol    = "tcp"
    cidr_blocks = ["0.0.0.0/0"]
  }

  # Microservices Internal Ports
  ingress {
    from_port   = 8081
    to_port     = 8085
    protocol    = "tcp"
    cidr_blocks = [var.vpc_cidr]
  }

  # PostgreSQL
  ingress {
    from_port   = 5432
    to_port     = 5434
    protocol    = "tcp"
    cidr_blocks = [var.vpc_cidr]
  }

  # Outbound All Traffic
  egress {
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }

  tags = {
    Name = "resolvenow-security-group"
  }
}

# ==============================================================================
# EC2 INSTANCE (HOSTING DOCKER CONTAINER STACK)
# ==============================================================================

resource "aws_instance" "app_server" {
  ami                    = var.ami_id
  instance_type          = var.instance_type
  subnet_id              = aws_subnet.public_subnet.id
  vpc_security_group_ids = [aws_security_group.microservices_sg.id]
  key_name               = var.key_pair_name

  user_data = <<-EOF
              #!/bin/bash
              apt-get update -y
              apt-get install -y docker.io docker-compose git
              systemctl start docker
              systemctl enable docker
              usermod -aG docker ubuntu

              # Clone ResolveNow Microservices repository
              git clone https://github.com/Ganeshmamidala/SOA-PROJECT.git /opt/resolvenow
              cd /opt/resolvenow
              docker-compose up -d
              EOF

  tags = {
    Name        = "resolvenow-docker-cluster"
    Environment = var.environment
    Project     = "ResolveNow"
  }
}
