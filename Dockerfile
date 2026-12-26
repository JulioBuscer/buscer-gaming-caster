FROM eclipse-temurin:25-jdk AS build
WORKDIR /app
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN ./mvnw --batch-mode --quiet dependency:go-offline
COPY src src
RUN ./mvnw --batch-mode --quiet -DskipTests package \
	&& java -Djarmode=tools -jar target/*.jar extract --layers --launcher --destination layers

FROM eclipse-temurin:25-jre
WORKDIR /app
RUN useradd --system caster
COPY --from=build /app/layers/dependencies/ ./
COPY --from=build /app/layers/spring-boot-loader/ ./
COPY --from=build /app/layers/snapshot-dependencies/ ./
COPY --from=build /app/layers/application/ ./
USER caster
# Pensado para 512 MB: deja memoria fuera del montón para hilos y clases.
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=50 -XX:+UseSerialGC -XX:TieredStopAtLevel=1"
CMD ["java", "org.springframework.boot.loader.launch.JarLauncher"]
