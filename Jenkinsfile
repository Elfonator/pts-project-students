// EXAMPLE only - this course does not require a live Jenkins server.
// Same stages are runnable locally via: scripts/pipeline-local.sh
//
// Course rules baked in:
// - non-zero Maven exit code must fail the stage
// - JUnit XML is published even when tests fail (post { always { ... } })
// - empty / missing reports are not treated as success (allowEmptyResults: false)
// - evidence lives under target/artifacts (see Artifacts.java)

pipeline {
    agent any

    options {
        timestamps()
        // Do not keep building further stages after a hard failure in an earlier stage.
        skipStagesAfterUnstable()
    }

    environment {
        // Prefer CI secrets over config/test.properties (never commit real keys).
        // BASE_URL         = 'http://app:8080/'
        // TEST_API_KEY     = credentials('testlab-test-api-key')
        // FIXTURES_MODE    = 'api'
        HEADLESS = 'true'
        ALLOW_HTTP = 'true'
    }

    stages {
        stage('Checkout & environment') {
            steps {
                checkout scm
                sh 'java -version'
                sh 'mvn -v'
            }
        }

        stage('API suite') {
            steps {
                // Profile suite-api keeps GUI/mobile out of this agent.
                sh 'mvn -B -Psuite-api clean test'
            }
        }

        // Optional later stages (need a browser / Appium agent). Keep commented until the agent exists.
        // stage('GUI + DB suite') {
        //     agent { label 'selenium' }
        //     steps {
        //         sh 'mvn -B -Psuite-gui test'
        //     }
        // }
        // stage('Mobile suite') {
        //     agent { label 'appium' }
        //     steps {
        //         sh 'mvn -B -Psuite-mobile test'
        //     }
        // }
    }

    post {
        always {
            // Pattern must match Surefire output. Empty file set = incomplete verification.
            junit testResults: '**/surefire-reports/TEST-*.xml',
                  allowEmptyResults: false

            // Diagnostics from Artifacts.java (screenshots, HTTP logs, run.properties).
            archiveArtifacts artifacts: 'target/artifacts/**/*',
                             allowEmptyArchive: true
        }
    }
}
