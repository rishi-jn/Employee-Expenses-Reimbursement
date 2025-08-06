FROM openjdk:17-jdk-slim
ENV APP_HOME=/app
WORKDIR $APP_HOME
COPY target/employeeExpenseManagement-1.0-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
