pipeline {
  agent any
  options { timestamps(); disableConcurrentBuilds(); buildDiscarder(logRotator(numToKeepStr: '20')) }
  environment {
    IMAGE_NAMESPACE = 'YOUR_DOCKERHUB_USERNAME'
    APP = 'acme-task-portal'
    REGISTRY = 'docker.io'
  }
  stages {
    stage('Checkout') { steps { checkout scm } }
    stage('Backend tests') { steps { dir('backend') { sh 'mvn -B -ntp clean verify' } } post { always { junit allowEmptyResults: true, testResults: 'backend/target/surefire-reports/*.xml' } } }
    stage('Frontend tests and build') { steps { dir('frontend') { sh 'npm install'; sh 'npm test'; sh 'npm run build' } } }
    stage('Filesystem scan') { steps { sh 'trivy fs --exit-code 1 --severity HIGH,CRITICAL --ignore-unfixed .' } }
    stage('Build images') {
      steps {
        script { env.TAG = "${env.BUILD_NUMBER}-${env.GIT_COMMIT.take(7)}" }
        sh 'docker build -t $REGISTRY/$IMAGE_NAMESPACE/$APP-backend:$TAG ./backend'
        sh 'docker build -t $REGISTRY/$IMAGE_NAMESPACE/$APP-frontend:$TAG ./frontend'
      }
    }
    stage('Image scan') {
      steps {
        sh 'trivy image --exit-code 1 --severity HIGH,CRITICAL $REGISTRY/$IMAGE_NAMESPACE/$APP-backend:$TAG'
        sh 'trivy image --exit-code 1 --severity HIGH,CRITICAL $REGISTRY/$IMAGE_NAMESPACE/$APP-frontend:$TAG'
      }
    }
    stage('Push images') {
      when { branch 'main' }
      steps {
        withCredentials([usernamePassword(credentialsId: 'docker-registry-credentials', usernameVariable: 'REG_USER', passwordVariable: 'REG_PASS')]) {
          sh 'echo "$REG_PASS" | docker login $REGISTRY -u "$REG_USER" --password-stdin'
          sh 'docker push $REGISTRY/$IMAGE_NAMESPACE/$APP-backend:$TAG'
          sh 'docker push $REGISTRY/$IMAGE_NAMESPACE/$APP-frontend:$TAG'
          sh 'docker logout $REGISTRY'
        }
      }
    }
    stage('Deploy Kubernetes') {
      when { branch 'main' }
      steps {
        withCredentials([file(credentialsId: 'kubeconfig', variable: 'KUBECONFIG')]) {
          sh 'kubectl set image deployment/acme-backend backend=$REGISTRY/$IMAGE_NAMESPACE/$APP-backend:$TAG -n acme'
          sh 'kubectl set image deployment/acme-frontend frontend=$REGISTRY/$IMAGE_NAMESPACE/$APP-frontend:$TAG -n acme'
          sh 'kubectl rollout status deployment/acme-backend -n acme --timeout=180s'
          sh 'kubectl rollout status deployment/acme-frontend -n acme --timeout=180s'
        }
      }
    }
  }
  post { failure { echo 'Pipeline failed: inspect logs and Kubernetes events.' } success { echo 'Build and deployment completed.' } }
}
