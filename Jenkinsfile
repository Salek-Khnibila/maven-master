pipeline {
    agent any

    tools {
        jdk 'JDK21'
        maven 'Maven 3.9.14'
    }

    stages {
        stage('Build') {
            steps {
                bat 'mvn --batch-mode clean package -DskipTests'
            }
        }
        stage('Test') {
            steps {
                bat 'mvn --batch-mode test'
            }
        }
    }
}