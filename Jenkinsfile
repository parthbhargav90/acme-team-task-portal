
pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '20'))
    }

    environment {
        IMAGE_NAMESPACE = 'parth9912'
        APP = 'acme-task-portal'
        REGISTRY = 'docker.io'
    }

    stages {

        // 1. Checkout source code from GitHub
        stage('Checkout') {
            steps {
                checkout scm

                script {
                    env.TAG = "${env.BUILD_NUMBER}-${env.GIT_COMMIT.take(7)}"

                    echo "Building Docker images with tag: ${env.TAG}"
                }
            }
        }

        // 2. Verify required tools
        stage('Verify Toolchain') {
            steps {
                bat 'java -version'
                bat 'mvn -version'
                bat 'node --version'
                bat 'npm --version'
                bat 'docker --version'
                bat 'docker info'
                bat 'trivy --version'
                bat 'kubectl version --client'
            }
        }

        // 3. Backend unit tests and Maven build
        stage('Backend Tests') {
            steps {
                dir('backend') {
                    bat 'mvn -B -ntp clean verify'
                }
            }

            post {
                always {
                    junit(
                        allowEmptyResults: true,
                        testResults: 'backend/target/surefire-reports/*.xml'
                    )
                }
            }
        }

        // 4. Frontend tests and production build
        stage('Frontend Tests and Build') {
            steps {
                dir('frontend') {
                    bat 'npm install --no-audit --no-fund'
                    bat 'npm test'
                    bat 'npm run build'
                }
            }
        }

        // 5. Scan source dependencies and filesystem
        stage('Filesystem Security Scan') {
            steps {
                bat 'trivy fs --exit-code 1 --severity HIGH,CRITICAL --ignore-unfixed .'
            }
        }

        // 6. Build backend and frontend Docker images
        stage('Build Docker Images') {
            steps {
                bat 'docker build -t "%REGISTRY%/%IMAGE_NAMESPACE%/%APP%-backend:%TAG%" ./backend'

                bat 'docker build -t "%REGISTRY%/%IMAGE_NAMESPACE%/%APP%-frontend:%TAG%" ./frontend'
            }
        }

        // 7. Scan Docker images for vulnerabilities
        stage('Docker Image Security Scan') {
            steps {
                bat 'trivy image --exit-code 1 --severity HIGH,CRITICAL "%REGISTRY%/%IMAGE_NAMESPACE%/%APP%-backend:%TAG%"'

                bat 'trivy image --exit-code 1 --severity HIGH,CRITICAL "%REGISTRY%/%IMAGE_NAMESPACE%/%APP%-frontend:%TAG%"'
            }
        }

        // 8. Push images to Docker Hub
        // Runs automatically after successful validation and image scans
        stage('Push Images to Docker Hub') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'docker-registry-credentials',
                        usernameVariable: 'REG_USER',
                        passwordVariable: 'REG_PASS'
                    )
                ]) {
                    script {
                        try {
                            bat 'echo %REG_PASS%| docker login %REGISTRY% -u "%REG_USER%" --password-stdin'

                            bat 'docker push "%REGISTRY%/%IMAGE_NAMESPACE%/%APP%-backend:%TAG%"'

                            bat 'docker push "%REGISTRY%/%IMAGE_NAMESPACE%/%APP%-frontend:%TAG%"'
                        } finally {
                            bat 'docker logout %REGISTRY%'
                        }
                    }
                }
            }
        }

        // 9. Deploy images to Minikube Kubernetes
        // Runs only after both images have been pushed successfully
        stage('Deploy to Kubernetes') {
            steps {
                withCredentials([
                    file(
                        credentialsId: 'kubeconfig',
                        variable: 'KUBECONFIG'
                    )
                ]) {
                    bat 'kubectl set image deployment/acme-backend backend=%REGISTRY%/%IMAGE_NAMESPACE%/%APP%-backend:%TAG% -n acme'

                    bat 'kubectl set image deployment/acme-frontend frontend=%REGISTRY%/%IMAGE_NAMESPACE%/%APP%-frontend:%TAG% -n acme'

                    bat 'kubectl rollout status deployment/acme-backend -n acme --timeout=180s'

                    bat 'kubectl rollout status deployment/acme-frontend -n acme --timeout=180s'

                    bat 'kubectl get pods -n acme'
                }
            }
        }
    }

    post {
        success {
            echo "CI/CD pipeline completed successfully. Deployed image tag: ${env.TAG}"
        }

        failure {
            echo 'CI/CD pipeline failed. Check the failed stage and console output.'
        }

        always {
            echo 'Pipeline execution finished.'
        }
    }
}
