FROM eclipse-temurin:17-jre
ARG SERVICE
WORKDIR /app
COPY ${SERVICE}/build/libs/${SERVICE}-[0-9]*-SNAPSHOT.jar app.jar
ENV JAVA_TOOL_OPTIONS="-Duser.timezone=UTC -XX:ActiveProcessorCount=2 -XX:+UseSerialGC -Xmx224m"
ENTRYPOINT ["java", "-jar", "app.jar"]
