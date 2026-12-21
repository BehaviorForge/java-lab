ARG JAVA_VERSION=21
FROM eclipse-temurin:${JAVA_VERSION}-jdk
WORKDIR /lab
COPY src/main/java/ .
RUN javac com/github/behaviorforge/javalab/printlnatomicity/*.java
CMD ["java", "com.github.behaviorforge.javalab.printlnatomicity.Check"]
