# 1. CAMBIO IMPORTANTE: Usamos OpenJDK 24 (versión ligera 'slim')
FROM openjdk:24-slim

# 2. Carpeta de trabajo
WORKDIR /app

# 3. Copiamos el JAR
COPY build/libs/*.jar app.jar

# 4. Exponemos puerto
EXPOSE 8080

# 5. Arrancamos
ENTRYPOINT ["java", "-jar", "app.jar"]