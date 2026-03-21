# 🚀 Job Nexus

![Java](https://img.shields.io/badge/Java-17-orange.svg)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.x-brightgreen.svg)
![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-2025.0.0-blue.svg)
![Docker](https://img.shields.io/badge/Docker-Enabled-blue.svg)
![Kubernetes](https://img.shields.io/badge/Kubernetes-Ready-326ce5.svg)
![RabbitMQ](https://img.shields.io/badge/RabbitMQ-Messaging-ff6600.svg)

**Job Nexus** is a highly scalable, fault-tolerant, and resilient microservices-based job portal. It empowers users to discover jobs, manage company profiles, and leave company reviews. Built with a modern cloud-native architecture, it leverages Spring Cloud ecosystem tools to ensure high availability and seamless inter-service communication.

---

## 📑 Table of Contents
1. [Features](#-features)
2. [Architecture](#-architecture)
3. [Tech Stack](#-tech-stack)
4. [Project Structure](#-project-structure)
5. [Getting Started](#-getting-started)
    - [Prerequisites](#prerequisites)
    - [Running with Docker Compose](#running-with-docker-compose-recommended)
    - [Running on Kubernetes](#running-on-kubernetes-k8s)
    - [Running Locally (Manual)](#running-locally-manual)
6. [API Documentation](#-api-documentation)
7. [Resilience & Fault Tolerance](#-resilience--fault-tolerance)
8. [Inter-Service Communication](#-inter-service-communication)
9. [Author](#-author)

---

## ✨ Features
* **Microservices Architecture:** Decoupled services for Jobs, Companies, and Reviews.
* **Centralized Configuration:** Externalized configuration management via Spring Cloud Config connected to a Git repository.
* **Dynamic Service Discovery:** Automatic registration and discovery of instances using Netflix Eureka.
* **API Gateway:** Centralized routing, cross-cutting concerns, and load balancing via Spring Cloud Gateway.
* **Asynchronous Messaging:** Event-driven updates (like recalculating company ratings) using RabbitMQ.
* **Resilience:** Circuit breakers and retry mechanisms implemented via Resilience4j to handle service degradation gracefully.
* **Distributed Tracing:** Request tracking across multiple microservices using Micrometer and Zipkin.
* **Container Orchestration:** Fully containerized with Docker and deployment-ready for Kubernetes clusters.

---

## 🏗️ Architecture

*(Note: You can add an architecture diagram image here)*

The system is composed of the following core components:
1. **Config Server (`ConfigServer`)**: Fetches configuration properties from a remote GitHub repository and serves them to all microservices at startup.
2. **Service Registry (`service-reg`)**: Acts as a phonebook (Eureka). Services register themselves here so they can discover each other without hardcoded IPs.
3. **API Gateway (`gateway`)**: The single entry point for all client requests. It routes traffic to the appropriate backend service (`jobms`, `companyms`, `reviewms`).
4. **Job Service (`jobms`)**: Manages job postings. It aggregates data by calling the Company and Review services to provide complete job details.
5. **Company Service (`companyms`)**: Manages company entities.
6. **Review Service (`reviewms`)**: Manages reviews. It pushes messages to a RabbitMQ queue when new reviews are added.

---

## 🛠️ Tech Stack

* **Core:** Java 17, Spring Boot, Spring Data JPA
* **Spring Cloud:** Eureka (Discovery), Config Server, Gateway, OpenFeign
* **Database:** PostgreSQL (Production), H2 (Testing)
* **Messaging Broker:** RabbitMQ
* **Observability:** Micrometer, Zipkin
* **Resilience:** Resilience4j
* **DevOps:** Docker, Docker Compose, Kubernetes (Minikube)

---

## 📂 Project Structure

```text
Job-Nexus/
├── ConfigServer/    # Config Server (Port 8080)
├── service-reg/     # Eureka Service Registry (Port 8761)
├── gateway/         # API Gateway (Port 8084)
├── companyms/       # Company Microservice (Port 8081)
├── jobms/           # Job Microservice (Port 8082)
├── reviewms/        # Review Microservice (Port 8083)
├── K8S/             # Kubernetes deployment manifests
└── docker-compose.yml


🚀 Getting StartedPrerequisitesJava 17+Maven 3.8+Docker & Docker ComposeMinikube / kubectl (Optional, for K8s deployment)Running with Docker Compose (Recommended)This approach spins up the databases, RabbitMQ, Zipkin, and all Spring Boot applications automatically.Bash# 1. Clone the repository
git clone [https://github.com/your-username/job-nexus.git](https://github.com/your-username/job-nexus.git)
cd job-nexus

# 2. Build and start all containers
docker-compose up -d --build

# 3. Verify running containers
docker ps
API Gateway: http://localhost:8084Eureka Dashboard: http://localhost:8761Zipkin UI: http://localhost:9411pgAdmin: http://localhost:5050Running on Kubernetes (K8s)Make sure Minikube is running (minikube start).Bash# Apply ConfigMaps, Secrets, and Volumes first
kubectl apply -f K8S/services/postgres/
kubectl apply -f K8S/services/rabbitmq/
kubectl apply -f K8S/services/zipkin/

# Apply Deployments and Services
kubectl apply -f K8S/bootstrap/company/
kubectl apply -f K8S/bootstrap/job/
kubectl apply -f K8S/bootstrap/review/

# Check pod status
kubectl get pods
Running Locally (Manual)If you wish to run the services via your IDE, you must start them in this specific order:Start PostgreSQL, RabbitMQ, and Zipkin locally (or via standalone docker containers).Start ConfigServer.Start service-reg (Eureka).Start the infrastructure services (companyms, reviewms, jobms).Start gateway.🔌 API DocumentationAll API requests should be routed through the API Gateway at http://localhost:8084.1. Jobs API (/jobs)MethodEndpointDescriptionGET/jobsRetrieve all jobsGET/jobs/{id}Retrieve a specific job (Includes Company & Review data)POST/jobsCreate a new jobPUT/jobs/{id}Update an existing jobDELETE/jobs/{id}Delete a jobSample POST Payload:JSON{
  "title": "Java Backend Developer",
  "description": "Looking for a Spring Boot expert.",
  "minSalary": "80000",
  "maxSalary": "120000",
  "location": "Agra",
  "companyId": 1
}
2. Companies API (/companies)MethodEndpointDescriptionGET/companiesRetrieve all companiesGET/companies/{id}Retrieve a specific companyPOST/companiesCreate a new company3. Reviews API (/reviews)MethodEndpointDescriptionGET/reviews?companyId={id}Retrieve all reviews for a companyPOST/reviews?companyId={id}Create a review for a companySample POST Payload:JSON{
  "title": "Great Place to Work",
  "description": "Excellent work-life balance and learning opportunities.",
  "rating": 4.5
}
🛡️ Resilience & Fault ToleranceThe jobms (Job Microservice) relies heavily on the companyms and reviewms. To prevent cascading failures, Resilience4j is implemented:Circuit Breaker: If the Company or Review service goes down, the Circuit Breaker opens, returning a default fallback response (e.g., "Company details temporarily unavailable") instead of crashing the Job service.Rate Limiter: Restricts the number of API calls made to downstream services within a specific timeframe.🤝 Inter-Service CommunicationSynchronous (OpenFeign): jobms uses Feign Clients to synchronously fetch company details and reviews when a user requests a specific job profile.Asynchronous (RabbitMQ): When a user posts a new review via reviewms, it asynchronously publishes a ReviewMessage to a RabbitMQ exchange. The companyms consumes this message and automatically recalculates the average rating for that company in the background.
