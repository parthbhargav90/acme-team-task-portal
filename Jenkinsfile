
pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '20'))
    }

    parameters {
        booleanParam(
            name: 'PUSH_IMAGES',
            defaultValue: false,
            description: 'Push Docker images to Docker Hub'
        )
        booleanParam(
            name: 'DEPLOY_KUBERNETES',
            defaultValue: false,
            description: 'Deploy images to Kubernetes'
        )
    }

    environment {
        IMAGE_NAMESPACE = 'YOUR_DOCKERHUB_USERNAME'
        APP = 'acme-task-portal'
        REGISTRY = 'docker.io'
    }

    stages {

        stage('Checkout') {
            steps {
                checkout scm
            }
        }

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

        stage('Frontend Tests and Build') {
            steps {
                dir('frontend') {
                    bat 'npm install --no-audit --no-fund'
                    bat 'npm test'
                    bat 'npm run build'
                }
            }
        }

        stage('Filesystem Security Scan') {
            steps {
                bat 'trivy fs --exit-code 1 --severity HIGH,CRITICAL --ignore-unfixed .'
            }
        }

        stage('Build Docker Images') {
            steps {
                script {
                    env.TAG = "${env.BUILD_NUMBER}-${env.GIT_COMMIT.take(7)}"
                }

                bat 'docker build -t "%REGISTRY%/%IMAGE_NAMESPACE%/%APP%-backend:%TAG%" ./backend'

                bat 'docker build -t "%REGISTRY%/%IMAGE_NAMESPACE%/%APP%-frontend:%TAG%" ./frontend'
            }
        }

        stage('Docker Image Security Scan') {
            steps {
                bat 'trivy image --exit-code 1 --severity HIGH,CRITICAL "%REGISTRY%/%IMAGE_NAMESPACE%/%APP%-backend:%TAG%"'

                bat 'trivy image --exit-code 1 --severity HIGH,CRITICAL "%REGISTRY%/%IMAGE_NAMESPACE%/%APP%-frontend:%TAG%"'
            }
        }

        stage('Push Images to Docker Hub') {
            when {
                expression {
                    params.PUSH_IMAGES &&
                    (env.BRANCH_NAME == 'main' || env.GIT_BRANCH == 'origin/main' || env.GIT_BRANCH == 'main')
                }
            }

            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'docker-registry-credentials',
                        usernameVariable: 'REG_USER',
                        passwordVariable: 'REG_PASS'
                    )
                ]) {
                    bat 'echo %REG_PASS%| docker login %REGISTRY% -u "%REG_USER%" --password-stdin'

                    bat 'docker push "%REGISTRY%/%IMAGE_NAMESPACE%/%APP%-backend:%TAG%"'

                    bat 'docker push "%REGISTRY%/%IMAGE_NAMESPACE%/%APP%-frontend:%TAG%"'

                    bat 'docker logout %REGISTRY%'
                }
            }
        }

        stage('Deploy to Kubernetes') {
            when {
                expression {
                    params.PUSH_IMAGES &&
                    params.DEPLOY_KUBERNETES &&
                    (env.BRANCH_NAME == 'main' || env.GIT_BRANCH == 'origin/main' || env.GIT_BRANCH == 'main')
                }
            }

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
                }
            }
        }
    }

    post {
        failure {
            echo 'Pipeline failed. Inspect the failed stage and console output.'
        }

        success {
            echo 'CI pipeline completed successfully.'
        }
    }
}
