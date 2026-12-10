pipeline {
    agent any

    // Outils configurés dans Manage Jenkins > Tools (noms à adapter)
    tools {
        maven 'Maven3'
        jdk   'JDK21'
    }


    environment {
        // Equivalent de MAVEN_OPTS + cache du GitLab CI
        MAVEN_OPTS = '-Dmaven.repo.local=.m2/repository -Xmx512m'
        MAVEN_CLI_OPTS = '--batch-mode --errors --fail-at-end'
        
        TOMCAT_URL = 'http://127.0.0.1:8081'
        APP_PATH   = '/tp-maven'

        // Variable masquée : crée TOMCAT_CREDS_USR et TOMCAT_CREDS_PSW
        // 'tomcat-creds' = ID du credential créé dans Jenkins
        TOMCAT_CREDS = credentials('tomcat-creds')
    }

    stages {

        // Equivalent de before_script
        stage('Préparation (before_script)') {
            steps {
                bat 'java -version'
                bat 'mvn -version'
                bat 'mvn -B clean'
            }
        }

        // stage('Build - compile') {
        //     steps {
        //         bat 'mvn -B compile'
        //     }
        // }

        // stage('Test') {
        //     steps {
        //         bat 'mvn -B test'
        //     }
        //     post {
        //         // Equivalent du rapport JUnit de GitLab
        //         always {
        //             junit testResults: 'target/surefire-reports/*.xml',
        //                   allowEmptyResults: true
        //         }
        //     }
        // }

        stage('Verify') {
    steps {
        bat 'mvn %MAVEN_CLI_OPTS% verify'
    }
    post {
        always {
            junit testResults: 'target/surefire-reports/*.xml',
                  allowEmptyResults: true
        }
    }
}
//     stage('SonarCloud Analysis') {
//     steps {
//         withCredentials([
//             string(
//                 credentialsId: 'sonarcloud-token',
//                 variable: 'SONAR_TOKEN'
//             )
//         ]) {
            
//                 bat '''
//                     mvn %MAVEN_CLI_OPTS% org.sonarsource.scanner.maven:sonar-maven-plugin:sonar ^
//                     -Dsonar.projectKey=Salek-Khnibila_maven-master ^
//                     -Dsonar.organization=salek-khnibila ^
//                     -Dsonar.host.url=https://sonarcloud.io ^
//                     -Dsonar.qualitygate.wait=true ^
//                     -Dsonar.qualitygate.timeout=300 ^
//                     -Dsonar.token=%SONAR_TOKEN%
//                 '''
            
//         }
//     }
// }

       
stage('Snyk Security Scan') {
    steps {
        withCredentials([
            string(
                credentialsId: 'snyk-token',
                variable: 'SNYK_TOKEN'
            )
        ]) {
            script {
                // 1. Analyze Maven dependencies
                def scanStatus = bat(
                    returnStatus: true,
                    script: 'snyk test --severity-threshold=high'
                )

                // 2. Upload dependency snapshot to Snyk Web
                bat 'snyk monitor --project-name=tp-maven'

                // 3. Fail the pipeline if vulnerabilities were found
                if (scanStatus != 0) {
                    error('Snyk detected high or critical vulnerabilities!')
                }
            }
        }
    }
}

        // stage('Package') {
        //     steps {
        //         bat 'mvn -B package -DskipTests'
        //         archiveArtifacts artifacts: 'target/*.war', fingerprint: true
        //     }
        // }

        stage('Install') {
            steps {
                // Installe le war dans le dépôt local (.m2)
                bat 'mvn -B install -DskipTests'
            }
        }

        // Equivalent de allow_failure: true
        stage('Site (allow_failure)') {
            steps {
                catchError(buildResult: 'SUCCESS', stageResult: 'UNSTABLE') {
                    bat 'mvn -B site'
                }
            }
        }

        stage('Deploy sur Tomcat') {
            steps {
                // Nécessite un utilisateur avec le rôle manager-script
                // dans conf\tomcat-users.xml. Quotes simples = secret non interpolé par Groovy.
                bat 'curl -f -u %TOMCAT_CREDS_USR%:%TOMCAT_CREDS_PSW% -T target\\tp-maven.war "%TOMCAT_URL%/manager/text/deploy?path=%APP_PATH%&update=true"'
            }
        }

    }

    // Equivalent de after_script
    post {
        always {
            echo "Fin du pipeline : ${currentBuild.currentResult}"
        }
        success {
            echo "Application disponible sur ${TOMCAT_URL}${APP_PATH}"
        }
        failure {
            echo 'Le pipeline a échoué, consultez la console.'
        }
    }
}
