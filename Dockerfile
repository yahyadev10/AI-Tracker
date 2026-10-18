# Build et run dans la même étape
FROM maven:3.9.6-eclipse-temurin-17
WORKDIR /app

# Copier les fichiers de configuration Maven
COPY pom.xml .
COPY .mvn .mvn
COPY mvnw .
COPY mvnw.cmd .

# Copier le code source
COPY src ./src

# Build l'application
RUN mvn clean package -DskipTests

# Exposer le port
EXPOSE 8080

# Lancer l'application
CMD ["java", "-jar", "target/TaskTracker-0.0.1-SNAPSHOT.jar"]
