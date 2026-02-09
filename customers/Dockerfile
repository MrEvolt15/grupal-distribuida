#docker build -f src/main/docker/Dockerfile -t app-customers .
#docker build -f src/main/docker/Dockerfile -t joelespinosa/app-customers .
#docker push joelespinosa/app-customers
FROM eclipse-temurin:21.0.9_10-jre-alpine-3.23

ENV LANGUAGE="en_US:en"

# Instalar cliente PostgreSQL y bash
RUN apk add --no-cache postgresql-client bash

# Crear directorio de la app
RUN mkdir /app
WORKDIR /app

# Copiar el JAR correcto
COPY build/libs/app-customers-0.0.1-SNAPSHOT.jar app.jar

# Exponer puerto de la aplicación
EXPOSE 8090

# Comando para ejecutar la aplicación
ENTRYPOINT ["java", "-jar", "app.jar"]

