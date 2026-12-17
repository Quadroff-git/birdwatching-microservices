# Birdwatching microservices

A WIP back-end REST-API for a birdwatching app built as a pet-project with Spring Boot microservices

## Technology stack:
- Java 17 + Spring Boot + Gradle
- PostgreSQL and H2 RDBMS for production and testing respectively
- RabbitMQ for asynchronous messaging between services (publisher already implemented, consumer coming Soon<sup>TM</sup>)

## Demo
Prerequisites: JDK 17 and Docker Compose.
1. execute `.\demo.ps1` or `bash demo.sh` on a clean repo clone. A `secret.env` is created automatically
2. follow the scripts output.
3. `docker compose -f compose.demo.yaml down` to stop