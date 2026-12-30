// Pipeline CI : build des images, scan Trivy, push sur Amazon ECR
pipeline {
    agent any

    options {
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    parameters {
        booleanParam(name: 'PUSH_ECR', defaultValue: false, description: 'Publier les images sur Amazon ECR')
        string(name: 'AWS_REGION', defaultValue: 'us-east-1', description: 'Region AWS')
    }

    environment {
        PROJET = 'location-voitures'
        SERVICES = 'discovery-service gateway-service auth-service vehicule-service reservation-service agent-service frontend'
    }

    stages {
        stage('Version') {
            steps {
                script {
                    // Tag des images = hash du commit : on sait quel code tourne
                    env.TAG = sh(returnStdout: true, script: 'git rev-parse --short HEAD').trim()
                }
                echo "Version des images : ${env.TAG}"
            }
        }

        stage('Build') {
            steps {
                sh '''
                    for s in $SERVICES; do
                        docker build -t $PROJET/$s:$TAG ./$s
                    done
                '''
            }
        }

        stage('Scan Trivy') {
            steps {
                // Tous les services sont scannes, puis le pipeline echoue s'il y a une faille CRITICAL
                sh '''
                    rm -rf rapports && mkdir rapports
                    echec=0
                    for s in $SERVICES; do
                        trivy image --severity CRITICAL --exit-code 1 --no-progress \
                            --output rapports/$s.txt $PROJET/$s:$TAG || echec=1
                        echo "===== $s ====="
                        cat rapports/$s.txt
                    done
                    exit $echec
                '''
            }
            post {
                always {
                    archiveArtifacts artifacts: 'rapports/*.txt', allowEmptyArchive: true
                }
            }
        }

        stage('Push ECR') {
            when { expression { params.PUSH_ECR } }
            steps {
                // Les cles AWS viennent des credentials Jenkins, jamais du depot Git
                withCredentials([
                    string(credentialsId: 'aws-access-key-id', variable: 'AWS_ACCESS_KEY_ID'),
                    string(credentialsId: 'aws-secret-access-key', variable: 'AWS_SECRET_ACCESS_KEY'),
                    string(credentialsId: 'aws-session-token', variable: 'AWS_SESSION_TOKEN')
                ]) {
                    sh '''
                        export AWS_DEFAULT_REGION=${AWS_REGION:-us-east-1}
                        compte=$(aws sts get-caller-identity --query Account --output text)
                        registre=$compte.dkr.ecr.$AWS_DEFAULT_REGION.amazonaws.com
                        aws ecr get-login-password | docker login --username AWS --password-stdin $registre
                        for s in $SERVICES; do
                            aws ecr describe-repositories --repository-names $PROJET/$s >/dev/null 2>&1 \
                                || aws ecr create-repository --repository-name $PROJET/$s >/dev/null
                            docker tag $PROJET/$s:$TAG $registre/$PROJET/$s:$TAG
                            docker push $registre/$PROJET/$s:$TAG
                        done
                        docker logout $registre
                    '''
                }
            }
        }
    }
}
