
pipeline {
    agent any

    stages {

        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build JAR') {
            steps {
                bat 'mvn clean package'
            }
        }

        stage('Success') {
            steps {
                echo 'Spring Boot application built successfully!'
            }
        }
    }
}
