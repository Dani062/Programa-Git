# ============================================================
# SISE Pro API - imagen para despliegue en la nube (Render)
# Etapa 1: compila y ejecuta las pruebas automáticas.
#          Si alguna prueba falla, la imagen no se construye
#          y la versión anterior sigue en línea.
# Etapa 2: imagen liviana solo con Java 17 y el .jar.
# ============================================================
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/prueba-0.0.1-SNAPSHOT.jar app.jar
# Ajusta la memoria de Java al plan gratuito (512 MB)
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75 -XX:+UseSerialGC -Xss512k"
EXPOSE 8080
CMD ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
