[![YouTube Channel](https://img.shields.io/badge/YouTube-KSVTech-red?logo=youtube)](https://www.youtube.com/@KsvTech)

# Spring Boot + MongoDB CRUD (KSV Tech)

MongoDB-ready CRUD API built with Spring Boot 3. Exposes clean endpoints and interactive docs via Swagger UI.

- **Swagger UI:** http://localhost:8080/swagger-ui/index.html#/
- **Database:** MongoDB (local or Atlas)
- **Status:** Ready to run

## Quick Start

1) Configure Mongo URI (local example):
```properties
# src/main/resources/application.properties
spring.data.mongodb.uri=mongodb://localhost:27017/ksvdb
