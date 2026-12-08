pipeline {

    agent any

    tools {
        maven 'Maven-3.9.16'
    }

    stages {

        stage('Build') {
            steps {
                bat 'mvn clean package -DskipTests'
            }
        }

        stage('Test') {
            steps {
                bat 'mvn test'
            }
        }
    }

    post {
        always {
            echo 'Publishing reports and archiving artifacts'

            catchError(buildResult: 'UNSTABLE', stageResult: 'UNSTABLE', message: 'Extent report publishing failed') {
                publishHTML([
                    reportDir: 'reports',
                    reportFiles: 'AutomationReport.html',
                    reportName: 'Extent Report',
                    keepAll: true,
                    alwaysLinkToLastBuild: true,
                    allowMissing: true
                ])
            }

            catchError(buildResult: 'UNSTABLE', stageResult: 'UNSTABLE', message: 'Cucumber report publishing failed') {
                cucumber buildStatus: 'UNCHANGED',
                    customCssFiles: '',
                    customJsFiles: '',
                    failedFeaturesNumber: -1,
                    failedScenariosNumber: -1,
                    failedStepsNumber: -1,
                    fileIncludePattern: 'cucumber.json',
                    jsonReportDirectory: 'reports',
                    pendingStepsNumber: -1,
                    reportTitle: 'Cucumber Report',
                    skippedStepsNumber: -1,
                    sortingMethod: 'ALPHABETICAL',
                    undefinedStepsNumber: -1
            }

            catchError(buildResult: 'UNSTABLE', stageResult: 'UNSTABLE', message: 'Artifact archiving failed') {
                archiveArtifacts artifacts: 'reports/**,target/screenshots/**', allowEmptyArchive: true
            }

            echo 'Pipeline post actions completed'
        }
    }
}
