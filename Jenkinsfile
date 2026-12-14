pipeline {
    agent { label 'windows-docker-agent02' }
    options { disableConcurrentBuilds() }
    triggers { pollSCM('H/5 * * * *') }
    stages {
        stage('Check Docker') {
            steps { bat 'docker version' }
        }
        stage('Build and test') {
            steps {
                bat 'docker build -t catalog-service:build-%BUILD_NUMBER% .'
                bat 'docker image inspect catalog-service:build-%BUILD_NUMBER% --format "{{.Id}}"'
            }
        }
        stage('Push Docker Image to AWS ECR') {
            steps {
                powershell(script: readFile('deploy/push-ecr.ps1'))
            }
        }
        stage('Deploy locally and check health') {
            steps { powershell(script: readFile('deploy/catalog-local.ps1')) }
        }
    }
}
