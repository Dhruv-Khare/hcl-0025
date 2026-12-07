FROM eclipse-temurin:27-jre-alpine
WORKDIR /app
COPY target/*.jar app.jar
EXPOSE 8761
ENTRYPOINT ["java", "-Xmx192m", "-jar", "app.jar"]
