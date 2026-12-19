
pipeline {
    agent any

    tools {
        maven 'maven'
    }

    environment {
        TOMCAT_HOST = 'http://18.61.73.48:8080/'
        TOMCAT_USER = 'vijay'
        TOMCAT_PASSWORD = 'password'
    }

    stages {
        stage('Checkout') {
            steps {
                git branch: "${params.BRANCH_NAME}",
                    url: 'https://github.com/chellari-vijaykrishna/railway-reservation.git'
            }
        }

        stage('Build') {
            steps {
                sh 'mvn clean package'
            }
        }

        stage('Sonar') {
            steps {
                sh 'mvn sonar:sonar'
            }
        }

        stage('Nexus') {
            steps {
                sh 'mvn deploy'
            }
        }

        stage('Deploy to External Tomcat') {
            steps {
                sh '''
                    curl --fail --show-error \
                    --user "${TOMCAT_USER}:${TOMCAT_PASSWORD}" \
                    --upload-file target/ap-temple-directory.war \
                    "${TOMCAT_HOST}manager/text/deploy?path=/ap-temple-directory&update=true"
                '''
            }
        }
    }
}
