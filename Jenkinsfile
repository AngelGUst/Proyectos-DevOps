// Pipeline de MediLink MX.
// Hay un job de Jenkins por entorno: medilink-test (rama test) y medilink-prod (rama prod).
// El entorno se toma de la rama; main y develop nunca se despliegan.
pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    environment {
        COMPOSE_FILE = 'docker-compose.deploy.yml'
    }

    stages {
        stage('Preparar entorno') {
            steps {
                script {
                    env.ENTORNO = (env.GIT_BRANCH ?: '').replaceFirst('^origin/', '')
                    if (!(env.ENTORNO in ['test', 'prod'])) {
                        error("La rama '${env.ENTORNO}' no se despliega. Solo test y prod.")
                    }
                    env.COMPOSE_PROJECT_NAME = "medilink-${env.ENTORNO}"
                    echo "Entorno de despliegue: ${env.ENTORNO}"
                }
            }
        }

        stage('Compilar y probar backend') {
            steps {
                sh '''
                    set -e
                    docker run --rm -v "$PWD/backend":/app -v maven-repo:/root/.m2 -w /app \
                        maven:3.9.9-eclipse-temurin-17 mvn -B -q test
                '''
            }
        }

        stage('Validar entorno') {
            steps {
                withCredentials([file(credentialsId: "medilink-${env.ENTORNO}-env", variable: 'ENV_FILE')]) {
                    sh '''
                        set -e
                        docker --version
                        docker compose version
                        docker compose -p "$COMPOSE_PROJECT_NAME" -f "$COMPOSE_FILE" --env-file "$ENV_FILE" config --quiet
                        echo "Configuracion de Docker Compose valida."
                    '''
                }
            }
        }

        stage('Parar servicios') {
            steps {
                withCredentials([file(credentialsId: "medilink-${env.ENTORNO}-env", variable: 'ENV_FILE')]) {
                    sh 'docker compose -p "$COMPOSE_PROJECT_NAME" -f "$COMPOSE_FILE" --env-file "$ENV_FILE" down --remove-orphans'
                }
            }
        }

        stage('Eliminar imagenes antiguas') {
            steps {
                withCredentials([file(credentialsId: "medilink-${env.ENTORNO}-env", variable: 'ENV_FILE')]) {
                    sh '''
                        IMAGES=$(docker compose -p "$COMPOSE_PROJECT_NAME" -f "$COMPOSE_FILE" --env-file "$ENV_FILE" config --images | sort -u)
                        for IMAGE in $IMAGES; do
                            echo "Eliminando imagen: $IMAGE"
                            docker rmi "$IMAGE" || true
                        done
                    '''
                }
            }
        }

        stage('Construir imagenes') {
            steps {
                withCredentials([file(credentialsId: "medilink-${env.ENTORNO}-env", variable: 'ENV_FILE')]) {
                    sh 'docker compose -p "$COMPOSE_PROJECT_NAME" -f "$COMPOSE_FILE" --env-file "$ENV_FILE" build --pull'
                }
            }
        }

        stage('Levantar servicios') {
            steps {
                withCredentials([file(credentialsId: "medilink-${env.ENTORNO}-env", variable: 'ENV_FILE')]) {
                    sh 'docker compose -p "$COMPOSE_PROJECT_NAME" -f "$COMPOSE_FILE" --env-file "$ENV_FILE" up -d --remove-orphans'
                }
            }
        }

        stage('Verificar servicios') {
            steps {
                withCredentials([file(credentialsId: "medilink-${env.ENTORNO}-env", variable: 'ENV_FILE')]) {
                    sh '''
                        set -e
                        . "$ENV_FILE"
                        docker compose -p "$COMPOSE_PROJECT_NAME" -f "$COMPOSE_FILE" --env-file "$ENV_FILE" ps
                        # Se verifica a traves del proxy inverso, igual que desde fuera del servidor.
                        for i in $(seq 1 30); do
                            if curl -fsSk "https://localhost${ENV_API_BASE}/v3/api-docs" >/dev/null 2>&1; then
                                echo "Backend disponible en ${ENV_API_BASE}/"
                                exit 0
                            fi
                            echo "Esperando al backend... (${i}/30)"
                            sleep 5
                        done
                        echo "El backend no respondio a tiempo."
                        docker logs --tail=100 "${ENTORNO}-medilink-backend"
                        exit 1
                    '''
                }
            }
        }
    }

    post {
        success {
            echo "Despliegue de ${env.ENTORNO} finalizado correctamente."
        }
        failure {
            echo 'Error durante la ejecucion. Revisa los logs de la etapa que fallo.'
        }
    }
}
