pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    environment {
        COMPOSE_PROJECT_NAME = 'medilink'
        COMPOSE_FILE         = 'docker-compose.yml'
        // Credencial de Jenkins de tipo "Secret file" cuyo contenido es el .env
        // (Jenkins la expone como la ruta de un archivo temporal)
        ENV_FILE             = credentials('medilink-env')
    }

    stages {
        stage('Validar entorno') {
            steps {
                echo 'Validando Docker, Compose y el archivo de variables ...'
                sh '''
                    set -e
                    docker --version
                    docker compose version

                    test -f "$COMPOSE_FILE"
                    test -n "$ENV_FILE" && test -f "$ENV_FILE"

                    # Valida que la interpolacion de variables del .env resuelva bien
                    docker compose -p "$COMPOSE_PROJECT_NAME" -f "$COMPOSE_FILE" \
                        --env-file "$ENV_FILE" config --quiet

                    echo "Configuracion de Docker Compose valida."
                '''
            }
        }

        stage('Parar servicios') {
            steps {
                echo 'Deteniendo contenedores ...'
                sh '''
                    set -e
                    docker compose -p "$COMPOSE_PROJECT_NAME" -f "$COMPOSE_FILE" \
                        --env-file "$ENV_FILE" down --remove-orphans
                '''
            }
        }

        stage('Eliminar imagenes antiguas') {
            steps {
                echo 'Eliminando imagenes antiguas ...'
                sh '''
                    set -e
                    IMAGES=$(docker compose -p "$COMPOSE_PROJECT_NAME" -f "$COMPOSE_FILE" \
                        --env-file "$ENV_FILE" config --images | sort -u)

                    for IMAGE in $IMAGES; do
                        echo "Eliminando imagen: $IMAGE"
                        docker rmi "$IMAGE" || true
                    done
                '''
            }
        }

        stage('Construir imagenes') {
            steps {
                echo 'Creando imagenes nuevas ...'
                sh '''
                    set -e
                    docker compose -p "$COMPOSE_PROJECT_NAME" -f "$COMPOSE_FILE" \
                        --env-file "$ENV_FILE" build --no-cache --pull
                '''
            }
        }

        stage('Levantar servicios') {
            steps {
                echo 'Levantando contenedores ...'
                sh '''
                    set -e
                    docker compose -p "$COMPOSE_PROJECT_NAME" -f "$COMPOSE_FILE" \
                        --env-file "$ENV_FILE" up -d --remove-orphans
                '''
            }
        }

        stage('Verificar servicios') {
            steps {
                echo 'Verificando estado de los servicios ...'
                sh '''
                    set -e
                    . "$ENV_FILE"

                    docker compose -p "$COMPOSE_PROJECT_NAME" -f "$COMPOSE_FILE" \
                        --env-file "$ENV_FILE" ps

                    if command -v curl >/dev/null 2>&1; then
                        for i in $(seq 1 30); do
                            if curl -fsS "http://localhost:${ENV_SERVER_PORT}/api/v3/api-docs" >/dev/null 2>&1; then
                                echo "Backend disponible en el puerto ${ENV_SERVER_PORT}."
                                exit 0
                            fi
                            echo "Esperando al backend... (${i}/30)"
                            sleep 5
                        done

                        echo "El backend no respondio a tiempo."
                        docker compose -p "$COMPOSE_PROJECT_NAME" -f "$COMPOSE_FILE" \
                            --env-file "$ENV_FILE" logs --tail=100 backend
                        exit 1
                    else
                        echo "curl no esta disponible; se omite la verificacion HTTP."
                    fi
                '''
            }
        }
    }

    post {
        success {
            echo 'Ejecucion del pipeline finalizada correctamente.'
        }

        failure {
            echo 'Error durante la ejecucion. Mostrando logs de los contenedores ...'
            sh '''
                . "$ENV_FILE" || true
                docker compose -p "$COMPOSE_PROJECT_NAME" -f "$COMPOSE_FILE" \
                    --env-file "$ENV_FILE" ps || true
                docker compose -p "$COMPOSE_PROJECT_NAME" -f "$COMPOSE_FILE" \
                    --env-file "$ENV_FILE" logs --tail=100 || true
            '''
        }

        always {
            echo 'Pipeline terminado.'
        }
    }
}
