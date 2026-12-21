ARG JAVA_VERSION=21
FROM maven:3.9-eclipse-temurin-21 AS dependencies
WORKDIR /lab
COPY pom.xml .
COPY logger-lookup-case/pom.xml logger-lookup-case/
RUN mvn -B -q -pl logger-lookup-case dependency:copy-dependencies

FROM eclipse-temurin:${JAVA_VERSION}-jdk
WORKDIR /lab
COPY --from=dependencies /lab/logger-lookup-case/target/dependency/ dependency/
COPY logger-lookup-case/src/main/java/ .
RUN javac -cp "dependency/*" com/github/behaviorforge/javalab/loggerlookup/*.java
CMD ["java", "-cp", ".:dependency/*", "com.github.behaviorforge.javalab.loggerlookup.LoggerNameBehavior"]
