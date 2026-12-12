pipeline {
  agent any
  tools { jdk 'jdk21'; maven 'maven3' }
  options { timeout(time: 30, unit: 'MINUTES'); timestamps(); buildDiscarder(logRotator(numToKeepStr: '20')) }
  parameters {
    choice(name: 'SUITE', choices: ['testng.xml', 'testng-smoke.xml', 'testng-regression.xml'], description: 'TestNG suite')
  }
  triggers { cron('H 6 * * 1-5') }
  stages {
    stage('Start Selenium Grid') {
      steps {
        sh 'docker compose up -d'
        sh 'for i in $(seq 1 30); do curl -sf http://localhost:4444/status | grep -q \'"ready": true\' && break; sleep 2; done'
      }
    }
    stage('Cross-browser tests') {
      steps { sh "mvn -B test -Dsuite=${params.SUITE} -DrunMode=grid -DgridUrl=http://localhost:4444/wd/hub" }
    }
    stage('Known defects (informational)') {
      steps {
        catchError(buildResult: 'SUCCESS', stageResult: 'UNSTABLE') {
          sh 'mvn -B test -Dsuite=testng-known-defects.xml -DrunMode=grid -DgridUrl=http://localhost:4444/wd/hub'
        }
      }
    }
  }
  post {
    always {
      sh 'docker compose down || true'
      junit 'target/surefire-reports/*.xml'
      allure includeProperties: false, results: [[path: 'target/allure-results']]
    }
  }
}
