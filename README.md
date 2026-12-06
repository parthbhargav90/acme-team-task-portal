# Acme Team Task Portal

Full-stack DevOps practice project using **Java 25**, Spring Boot 3.5.16, Maven 3.10.x, PostgreSQL 16, React 18, Docker, Jenkins, Kubernetes, Terraform, Prometheus and Grafana.

## Technology versions

| Component | Version |
|---|---|
| Java | 25 (Eclipse Temurin) |
| Spring Boot | 3.5.16 (supports Java 25) |
| Maven | 3.10.2 in the backend build image; Maven 3.9+ also works locally |
| Backend runtime | Eclipse Temurin 25 JRE |
| Frontend | React 18 / Vite / Node.js 20 |
| Database | PostgreSQL 16 |
| Container orchestration | Kubernetes (Minikube locally; EKS via Terraform) |

## 1. Install Java 25 on Windows

Install the Eclipse Temurin JDK 25:

```powershell
winget install EclipseAdoptium.Temurin.25.JDK
```

Close and reopen PowerShell, then verify:

```powershell
java -version
javac -version
mvn -version
```

The Java output should report version `25`. If `java -version` still reports 21, check `JAVA_HOME` and ensure `%JAVA_HOME%\\bin` appears before older Java paths in `PATH`.

Official installer guidance: https://adoptium.net/installation/

## 2. Run locally with Docker Compose

Docker Compose builds the backend using Java 25 and runs it on a Java 25 JRE container. PostgreSQL also runs in Docker; it is not installed directly on your Windows host when using this workflow.

1. Extract the repository and open the project root.
2. Copy `.env.example` to `.env` and replace the sample database password.
3. Run:

```powershell
docker compose up --build
```

4. Open:
   - Frontend: http://localhost:8080
   - Backend API: http://localhost:8081/api/tasks
   - Health: http://localhost:8081/actuator/health

Stop the stack with `Ctrl+C`, then `docker compose down`. To retain database data, do not add `-v`. To delete the local database volume as well, use `docker compose down -v`.

## 3. Run backend directly on your machine

Use this only if you want the Spring Boot process to run on Windows while PostgreSQL remains in Docker.

```powershell
cd backend
mvn -version
mvn clean verify
mvn spring-boot:run
```

Ensure Java 25 is the active JDK. The datasource configuration can be supplied through the `SPRING_DATASOURCE_*` environment variables. When the backend runs on the host, the PostgreSQL URL must use `localhost:5432`; inside Docker Compose, it must use the service hostname `postgres:5432`.

## 4. Frontend development

```powershell
cd frontend
npm ci
npm run dev
```

Vite proxies `/api` requests to `localhost:8081`.

## 5. Jenkins CI/CD

Create a Jenkins Pipeline job pointing to this Git repository. The Jenkins agent must have:

- JDK 25 configured as the active Java toolchain
- Maven 3.9+ (the backend Docker build uses Maven 3.10.2 with Temurin 25)
- Node.js 20+
- Docker CLI and access to a Docker daemon
- `kubectl` and Trivy

The pipeline checks the toolchain, runs backend verification, runs frontend tests/build, performs Trivy filesystem and image scans, builds Docker images, pushes images on `main`, and deploys the images to Kubernetes on `main`.

Configure Jenkins credentials:
- `docker-registry-credentials`: Docker registry username/password
- `kubeconfig`: Kubernetes kubeconfig as a Secret file

Set `IMAGE_NAMESPACE` in the Jenkinsfile to your Docker Hub username. Update image names, Kubernetes namespace and credentials before enabling push/deploy stages. Do not commit registry credentials or kubeconfig to Git.

## 6. Kubernetes / Minikube

Create the namespace and database secret before applying workloads:

```powershell
kubectl apply -f k8s/namespace.yaml
kubectl -n acme create secret generic postgres-secret --from-literal=POSTGRES_DB=acme --from-literal=POSTGRES_USER=acme --from-literal=POSTGRES_PASSWORD='CHANGE_ME'
kubectl apply -f k8s/
```

Update the image names in the deployment manifests to match your registry. Install an Ingress controller before using the included Ingress resource. Confirm the Java 25 backend image starts successfully:

```powershell
kubectl get pods -n acme
kubectl logs deployment/acme-backend -n acme
kubectl rollout status deployment/acme-backend -n acme
```

## 7. Terraform / AWS

`terraform/` contains VPC and EKS infrastructure definitions. Start with:

```bash
terraform init
terraform fmt -check
terraform validate
terraform plan
```

Review the plan and estimated costs before `terraform apply`. EKS, NAT gateways, load balancers and related resources incur charges. Do not provision cloud resources until you understand the cost and cleanup process.

## 8. Monitoring

The `monitoring/` folder contains a Prometheus configuration and a Docker Compose stack for Prometheus/Grafana. Run it separately:

```powershell
cd monitoring
docker compose up -d
```

## Production caveats

This is a runnable learning MVP and deployment scaffold, not audited production software. It does not implement user authentication, authorization, hardened multi-tenant access, or a complete production secrets lifecycle. Do not expose it publicly as-is. Before production, add OIDC/JWT, RBAC, Flyway/Liquibase migrations, managed secrets, TLS, WAF, network policies, SBOM/image signing, backups, log aggregation, alerting, resource sizing and tested disaster recovery.

## Java 25 compatibility reference

Spring Boot 3.5.16 officially supports Java versions up to and including Java 25:
https://docs.spring.io/spring-boot/3.5/system-requirements.html
