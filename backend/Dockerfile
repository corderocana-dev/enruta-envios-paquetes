# --- Etapa 1: compilar. Lleva Maven y el JDK, y se descarta al terminar ---
FROM maven:3.9-eclipse-temurin-21-alpine AS build
WORKDIR /app

# Primero solo el pom.xml: si no cambia, Docker reutiliza las dependencias ya descargadas
COPY pom.xml .
RUN mvn -B -ntp -q dependency:go-offline

# Los tests no se ejecutan aquí porque necesitan Docker; se lanzan con "mvnw verify"
COPY src ./src
RUN mvn -B -ntp -q package -DskipTests

# --- Etapa 2: ejecutar. Solo lleva Java (JRE) y el .jar, así la imagen pesa menos ---
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Usuario sin privilegios: si alguien ataca la API, no es administrador del contenedor
RUN addgroup -S enruta && adduser -S enruta -G enruta
COPY --from=build /app/target/enruta-api-*.jar app.jar
USER enruta

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
