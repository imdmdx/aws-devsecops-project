pipeline {

    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
    }

    environment {
        APP_NAME = "devsecops-app"
    }

    stages {

        stage('Checkout Source Code') {
            steps {
                echo 'Checking out source code from GitHub'

                checkout scm
            }
        }

        stage('Check Environment') {
            steps {
                echo 'Checking Java, Maven and Git'

                sh '''
                    java -version
                    mvn -version
                    git --version
                '''
            }
        }

        stage('Build Application') {
            steps {
                echo 'Building Spring Boot application'

                dir('application') {
                    sh 'mvn -B -ntp clean compile'
                }
            }
        }

        stage('Unit Testing') {
            steps {
                echo 'Running application unit tests'

                dir('application') {
                    sh 'mvn -B -ntp test'
                }
            }

            post {
                always {
                    junit(
                        testResults: 'application/target/surefire-reports/*.xml',
                        allowEmptyResults: true
                    )
                }
            }
        }
	
	stage('SonarQube Analysis') {
            steps {
		withSonarQubeEnv('SonarQube') {
                    withCredentials([
                        usernamePassword(
                            credentialsId: 'sonar-token',
                            usernameVariable: 'SONAR_USERNAME',
                            passwordVariable: 'SONAR_PASSWORD'
                        )
                    ]) {
                        dir('application') {
                            sh '''
                                mvn -B -ntp sonar:sonar \
                                -Dsonar.projectKey=devsecops-app \
                                -Dsonar.projectName="DevSecOps Application" \
                                -Dsonar.host.url=http://13.127.104.251:9000 \
                                -Dsonar.token="$SONAR_PASSWORD"
                            '''
                        }
                     }
                 }
             }

	}
	stage('Quality Gate') {
    	    steps {
       		timeout(time: 5, unit: 'MINUTES') {
            	    script {
                        def qualityGate = waitForQualityGate()
                        if (qualityGate.status != 'OK') {
                            error "Quality Gate failed: ${qualityGate.status}"
	                }
                        echo 'SonarQube Quality Gate PASSED'
                    }
                }
            }
        }


        stage('Package Application') {
            steps {
                echo 'Packaging Spring Boot application'

                dir('application') {
                    sh 'mvn -B -ntp package -DskipTests'
                }
            }
        }

        stage('Archive Artifacts') {
            steps {
                archiveArtifacts(
                    artifacts: 'application/target/*.jar',
                    fingerprint: true
                )
            }
        }
    }

    post {

        success {
            echo 'SUCCESS: Application build completed!'
        }

        failure {
            echo 'FAILED: Please check Jenkins console output.'
        }

        always {
            echo 'Jenkins pipeline execution completed.'
        }
    }
}
