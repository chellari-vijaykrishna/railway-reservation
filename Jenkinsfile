pipeline {
    agent any

    tools {
        // Configure these names under Manage Jenkins -> Tools.
        jdk 'JDK21'
        maven 'Maven3'
    }

    environment {
        // Change these values to match your external Tomcat server.
        TOMCAT_HOST = '192.168.1.100'
        TOMCAT_USER = 'deploy'
        TOMCAT_WEBAPPS = '/opt/tomcat/webapps'
        WAR_NAME = 'railway-reservation.war'
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build WAR') {
            steps {
                sh 'mvn -B clean package'
            }
        }

        stage('Verify WAR') {
            steps {
                sh 'test -f target/railway-reservation.war'
                archiveArtifacts artifacts: 'target/railway-reservation.war', fingerprint: true
            }
        }

        stage('Deploy to External Tomcat') {
            steps {
                // Add an "SSH Username with private key" credential in Jenkins
                // with ID: tomcat-ssh-key. The deploy user must be allowed to
                // write to TOMCAT_WEBAPPS (or use a controlled sudo deployment script).
                sshagent(credentials: ['tomcat-ssh-key']) {
                    sh '''
                        set -eu
                        scp -o StrictHostKeyChecking=accept-new                             target/${WAR_NAME}                             ${TOMCAT_USER}@${TOMCAT_HOST}:/tmp/${WAR_NAME}.upload

                        ssh -o StrictHostKeyChecking=accept-new                             ${TOMCAT_USER}@${TOMCAT_HOST}                             "mv /tmp/${WAR_NAME}.upload ${TOMCAT_WEBAPPS}/${WAR_NAME}"
                    '''
                }
            }
        }
    }

    post {
        success {
            echo 'WAR deployed. Check the Tomcat logs and open /railway-reservation/.'
        }
        failure {
            echo 'Pipeline failed. Check the failed stage and Jenkins console output.'
        }
    }
}
