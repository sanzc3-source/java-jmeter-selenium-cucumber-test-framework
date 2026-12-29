// Start a fresh shop, run the functional tests, then let a load test decide if the build is fast enough.
// Needs Docker Desktop on the Jenkins machine. The run stops the local shop when it ends.
pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
        timeout(time: 30, unit: 'MINUTES')
    }

    parameters {
        choice(name: 'SUITE', choices: ['@regression', '@api', '@ui', '@mock'], description: 'Which Cucumber tag to run')
        booleanParam(name: 'LOAD_TEST', defaultValue: true, description: 'Run the JMeter load test after the functional tests')
        string(name: 'LOAD_SECONDS', defaultValue: '120', description: 'How long the load test runs')
        string(name: 'P95_LIMIT_MS', defaultValue: '200', description: 'The build fails if p95 response time reaches this')
    }

    environment {
        // A fixed name, so every build reuses the same test image
        COMPOSE_PROJECT_NAME = 'java-jmeter-selenium-cucumber-test-framework'
        // Where Docker is installed on a Mac
        PATH = "/usr/local/bin:/opt/homebrew/bin:${env.PATH}"
    }

    stages {

        stage('Docker check') {
            steps {
                sh '''
                    docker info >/dev/null 2>&1 || open -g -a Docker || true
                    for i in $(seq 1 60); do docker info >/dev/null 2>&1 && exit 0; sleep 3; done
                    echo "Docker is not running"; exit 1
                '''
            }
        }

        stage('Start the shop') {
            steps {
                sh '''
                    rm -rf artifacts perf/results
                    mkdir -p artifacts perf/results
                    rm -f shop/.env
                    # The shop keeps its own project name; with no shop/.env, start.sh wipes the old one first
                    COMPOSE_PROJECT_NAME=toolshop bash shop/start.sh
                '''
            }
        }

        stage('Functional tests') {
            steps {
                sh 'TAGS="$SUITE" docker compose run --rm tests'
            }
        }

        stage('Load test gate') {
            when { expression { params.LOAD_TEST } }
            steps {
                sh '''
                    # Build only if missing, so a slow download site cannot break the pipeline
                    docker image inspect toolshop-jmeter:5.6.3 >/dev/null 2>&1 || docker build -q -t toolshop-jmeter:5.6.3 perf
                    docker run --rm --network toolshop_default -v "$PWD/perf:/home/jmeter/perf" toolshop-jmeter:5.6.3 \
                        -n -t perf/cart.jmx -Jduration="$LOAD_SECONDS" \
                        -l perf/results/gate.jtl -j perf/results/gate.log -e -o perf/results/gate-report
                    # A non-zero exit code here turns the build red
                    bash perf/check.sh perf/results/gate.jtl "$P95_LIMIT_MS"
                '''
            }
        }
    }

    post {
        always {
            // Keep the reports with the build, pass or fail
            archiveArtifacts artifacts: 'artifacts/**, perf/results/**', allowEmptyArchive: true
            sh '''
                docker compose down --remove-orphans || true
                [ -f shop/.env ] && (cd shop && docker compose -p toolshop down -v) || true
            '''
        }
    }
}
