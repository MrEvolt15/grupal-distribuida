# Java 21 para compatibilidad con Spring Boot 3 / Vaadin 24+
FROM eclipse-temurin:21-jdk-alpine

# Variables de entorno para microservicios
ENV BOOKS_API_URL=http://books:8080/books
ENV BOOK_DETAIL_API_URL=http://books:8080/books/{isbn}
ENV SERVER_PORT=8082

# Directorio de la app dentro del contenedor
WORKDIR /app

# Copiamos el jar compilado
COPY build/libs/*.jar app.jar

# Puerto que usará Vaadin
EXPOSE 8082

# Ejecutar la app
ENTRYPOINT ["java","-jar","app.jar"]
