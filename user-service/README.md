# User Service

Microservice for card management and user management.

## Techs
- Java 21
- Spring Boot 3.3.5
- Spring Data JPA
- PostgreSQL 15
- Redis
- Liquibase
- Docker
- MapStruct

## Run

### Local
```bash
# run PostgreSQL
docker-compose up postgres redis

# run application
mvn spring-boot:run -Dspring-boot.run.profiles=local