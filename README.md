# Zenda Payment Service – End-to-End DevOps Project

## 1. Project Overview

This project demonstrates an end-to-end DevOps and SRE implementation for a Spring Boot REST API.

It covers:
- Application development and automated testing
- Docker containerization
- GitHub Actions CI/CD
- AWS ECR image publishing
- Kubernetes deployment
- Argo CD GitOps
- Horizontal Pod Autoscaling
- Prometheus and Grafana monitoring
- Alertmanager Gmail notifications
- Kubernetes persistent storage
- Gitleaks and Trivy security scanning

## 2. Architecture

The workflow follows a Git-based deployment model. GitHub Actions builds and publishes the application image, updates the Kubernetes manifest, and Argo CD reconciles the cluster with the desired state in Git.

```mermaid
flowchart TD
    A[Developer] --> B[GitHub Develop Branch]
    B --> C[GitHub Actions]
    C --> D[Maven Build and Tests]
    C --> E[Gitleaks Secret Scan]
    D --> F[Docker Build]
    E --> F
    F --> G[Trivy Image Scan]
    G --> H[Amazon ECR]
    H --> I[Update Kubernetes Manifest]
    I --> J[GitHub Repository]
    J --> K[Argo CD]
    K --> L[Kubernetes kind Cluster]
    L --> M[Spring Boot Payment Service]
    M --> N[Prometheus]
    N --> O[Grafana]
    N --> P[Alertmanager]
    P --> Q[Gmail Notifications]

```
## 3. Application Details

Application: `zenda-payment-service`

Runtime: Java 17, Spring Boot 4.2.0

Port: `8080`

### REST API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/health` | Application health |
| GET | `/api/v1/students` | Sample student records |
| GET | `/api/v1/payments` | Sample payment records |
| GET | `/actuator/health` | Spring Boot health |
| GET | `/actuator/prometheus` | Prometheus metrics |

The student and payment endpoints currently return sample in-memory data.

### Local Build and Run

```bash
mvn clean verify
mvn spring-boot:run
```

## 4. Kubernetes Deployment

The assessment environment uses a single-node kind cluster hosted on an AWS EC2 Ubuntu instance.

Namespaces:
- `zenda`
- `argocd`
- `monitoring`

Kubernetes manifests:

```text
k8s/
├── deployment.yaml
├── service.yaml
└── hpa.yaml
```

## 5. Monitoring and Observability

The monitoring stack consists of Prometheus, Grafana and Alertmanager.

### Prometheus

- Scrape interval: 15 seconds.
- Collects Spring Boot Actuator metrics.
- Evaluates application alert rules.
- Sends firing alerts to Alertmanager.

Metrics endpoint:

`/actuator/prometheus`

### Grafana

The Zenda Payment Service dashboard contains five panels:

1. JVM Memory Usage
2. CPU Utilization
3. HTTP Request Rate
4. Application Availability
5. HTTP Response Time p95

Prometheus is configured as the Grafana datasource.

### Alertmanager

Alertmanager sends notifications through Gmail SMTP.

SMTP credentials are stored in a Kubernetes Secret and mounted into the container. Credentials must never be committed to Git.

### Configured Alert Rules

| Alert | Condition | Severity |
|---|---|---|
| ApplicationDown | Target unavailable for 1 minute | Critical |
| HighCPUUsage | CPU above 80% for 2 minutes | Warning |
| HighMemoryUsage | JVM heap above 85% for 2 minutes | Warning |
| HighHTTPResponseTime | HTTP p95 above 1 second for 2 minutes | Warning |

### Monitoring commands

```bash
kubectl get pods -n monitoring
kubectl get services -n monitoring
kubectl get pvc -n monitoring
kubectl logs deployment/prometheus -n monitoring
kubectl logs deployment/grafana -n monitoring
kubectl logs deployment/alertmanager -n monitoring
```

## 6. CI/CD Pipeline

GitHub Actions automates the build, test, security scanning and image publishing workflow.

Pipeline stages:
1. Checkout the source code.
2. Build the Spring Boot application using Maven.
3. Run unit tests using `mvn clean verify`.
4. Scan the repository for exposed secrets using Gitleaks.
5. Build the Docker image.
6. Scan the image using Trivy.
7. Authenticate to AWS using GitHub OIDC.
8. Push the image to Amazon ECR.
9. Update the Kubernetes deployment manifest with the new image tag.
10. Commit the manifest update to the `develop` branch.

The deployment manifest update triggers Argo CD to reconcile the Kubernetes cluster.

## 7. Docker and Amazon ECR

The application uses a multi-stage Docker build with Java 17.

- Maven builds the application in the builder stage.
- The runtime stage uses a Java 17 JRE image.
- The application runs as a non-root user.
- Docker images are stored in Amazon Elastic Container Registry (ECR).

## 8. GitOps with Argo CD

Argo CD continuously monitors the Git repository and deploys the Kubernetes manifests from the `k8s` directory.

Automated sync is enabled with:
- Prune: removes resources deleted from Git.
- Self-heal: reconciles manual cluster changes with Git.
- Git repository: `https://github.com/MdAquib43/zenda-devops-assessment.git`
- Branch: `develop`

## 9. Horizontal Pod Autoscaling

The application uses a Kubernetes Horizontal Pod Autoscaler (HPA).

- Minimum replicas: 2
- Maximum replicas: 5
- CPU utilization target: 60%
- Scale-up and scale-down behavior is configured in `k8s/hpa.yaml`.

The HPA was tested by generating HTTP load. The deployment scaled from 2 to 5 replicas and returned to 2 replicas after the load stopped.

## 10. Persistent Storage

PersistentVolumeClaims are configured for the monitoring components:

| Component | PVC size |
|---|---:|
| Prometheus | 5Gi |
| Grafana | 2Gi |
| Alertmanager | 1Gi |

The cluster uses the `standard` StorageClass with the local-path provisioner.

This is a single-node kind lab environment. Storage is backed by the EC2 host and is not highly available. The configured PV reclaim policy is `Delete`.

## 11. Security Practices

- GitHub Actions uses AWS OIDC instead of long-lived AWS access keys.
- Gitleaks scans the repository for exposed secrets.
- Trivy scans the built container image.
- The application container runs as a non-root user.
- SMTP and Grafana credentials are stored in Kubernetes Secrets, not committed to Git.
- Kubernetes deployment resources define CPU and memory requests and limits.

## 12. Environment Scope and Limitations

This is an assessment lab, not a production high-availability deployment.

- Kubernetes runs as a single-node kind cluster on one AWS EC2 instance.
- Student and payment endpoints return sample in-memory data; no database is configured.
- Persistent storage uses local-path volumes on the kind node.
- The ECR image pull secret requires periodic refresh because ECR login tokens expire.
- Metrics Server uses a lab-specific kubelet TLS setting.

## 13. Items Outside the Implemented Scope

- **SonarQube:** Static code analysis was not integrated because the available analysis setup required a paid plan. Gitleaks and Trivy were implemented for secret detection and container vulnerability scanning.
- **Terraform:** Terraform-based infrastructure provisioning was not included. The assessment was implemented using an existing AWS EC2 environment hosting a single-node kind Kubernetes cluster.

## 14. Useful Verification Commands

```bash
kubectl get pods -n zenda
kubectl get deployment,service,hpa -n zenda
kubectl get applications -n argocd
kubectl get pods -n monitoring
kubectl get pvc -n monitoring
kubectl get nodes
```

## 15. Application Homepage

The application provides a simple HTML dashboard at the root endpoint (`/`).

The dashboard displays:
- Zenda Payment Service application name
- Application running status
- API Health link
- Students API link
- Payments API link

Homepage URL: `http://localhost:8080/`

## 16. Prerequisites

The following tools are required:

- Java 17
- Maven
- Git
- Docker
- AWS CLI
- kubectl
- kind
- AWS account with ECR access

## 17. Clone the Repository

```bash
git clone -b develop https://github.com/MdAquib43/zenda-devops-assessment.git
cd zenda-devops-assessment
```

Navigate to the directory containing `pom.xml` before running Maven commands.

## 18. Build and Run the Application

Build and test:

```bash
mvn clean verify
```

Start the application:

```bash
mvn spring-boot:run
```

Application endpoints:

- Homepage: http://localhost:8080/
- Health: http://localhost:8080/api/health
- Students: http://localhost:8080/api/v1/students
- Payments: http://localhost:8080/api/v1/payments

## 19. Docker Build

Build the Docker image:

```bash
docker build -t zenda-payment-service:v1 .
```

GitHub Actions handles image scanning and publishing to Amazon ECR.

## 20. Kubernetes Deployment

Apply Kubernetes manifests:

```bash
kubectl apply -f k8s/
```

Verify resources:

```bash
kubectl get pods -n zenda
kubectl get deployments -n zenda
kubectl get services -n zenda
kubectl get hpa -n zenda
```

## 21. Access the Application Through Kubernetes

Forward the Kubernetes service:

```bash
kubectl port-forward -n zenda svc/zenda-payment-service 8081:8080
```

Access the application:

- Homepage: http://localhost:8081/
- Health: http://localhost:8081/api/health

## 22. GitOps Verification

Check Argo CD applications:

```bash
kubectl get applications -n argocd
```

Verify that the application is Synced and Healthy in the Argo CD dashboard.

Automated synchronization is enabled.

## 23. Screenshot Evidence

A collection of timestamped screenshots is available in the `screenshots/` directory to demonstrate the implementation, execution and validation of the assessment requirements.

The `screenshots/` directory contains evidence of the assessment implementation:

- Spring Boot application execution
- Docker image build and ECR publishing
- GitHub Actions CI/CD pipeline
- Gitleaks and Trivy security scans
- Kubernetes deployment and running pods
- Kubernetes service configuration
- Argo CD synchronization
- Application homepage and health endpoint
- Horizontal Pod Autoscaling
- Prometheus and Grafana monitoring
- Alertmanager email notifications
- GitOps rollback and recovery


## ECR Authentication Management

- ECR authentication credentials are refreshed using a shell script.
- A cron job refreshes the Kubernetes image pull secret every six hours.
- A systemd oneshot service refreshes credentials after EC2 startup.
- Docker uses the `unless-stopped` restart policy for the kind control-plane container.
- Kubernetes uses the refreshed `ecr-registry-secret` to pull images from Amazon ECR.


