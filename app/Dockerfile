FROM openjdk:17-jdk-slim

WORKDIR /app

# Copy Maven wrapper and pom.xml
COPY pom.xml ./
COPY .mvn .mvn
COPY mvnw ./

# Download dependencies
RUN ./mvnw dependency:go-offline -B

# Copy source code
COPY src ./src
COPY frontend ./frontend
COPY package*.json ./
COPY tsconfig.json ./
COPY types.d.ts ./

# Build application
RUN ./mvnw clean package -Pproduction -DskipTests

# Runtime stage
FROM openjdk:17-slim

WORKDIR /app

# Copy built JAR
COPY --from=0 /app/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]