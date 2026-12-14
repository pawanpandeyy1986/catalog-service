pipeline {

    agent {
        label 'windows-docker-agent02'
    }

    options {
        disableConcurrentBuilds()
        skipDefaultCheckout(true)
    }

    environment {
        IMAGE_NAME = 'catalog-service'
    }

    stages {

        stage('Checkout') {
            steps {
                echo 'Checking out source code from GitHub'
                checkout scm
            }
        }

        stage('Verify Environment') {
            steps {
                echo 'Checking Git and Docker'
                bat 'git --version'
                bat 'docker version'
            }
        }

        stage('Build Docker Image') {
            steps {
                echo 'Building application and Docker image'

                bat 'docker build -t %IMAGE_NAME%:build-%BUILD_NUMBER% .'
            }
        }

        stage('Verify Docker Image') {
            steps {
                bat 'docker image inspect %IMAGE_NAME%:build-%BUILD_NUMBER% --format "{{.Id}}"'
            }
        }
    }

    post {
        success {
            echo 'Pipeline completed successfully!'
        }

        failure {
            echo 'Pipeline execution failed!'
        }
    }
}
