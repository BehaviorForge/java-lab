ARG JAVA_VERSION=21
FROM eclipse-temurin:${JAVA_VERSION}-jdk
WORKDIR /lab
COPY src/main/java/ .
RUN javac com/github/behaviorforge/javalab/printlnatomicity/*.java
ENV PKG=com.github.behaviorforge.javalab.printlnatomicity
SHELL ["/bin/bash", "-eo", "pipefail", "-c"]
CMD java $PKG.PrintlnMarkerWriter | java $PKG.OutputChecker System.out.println && \
    java $PKG.FileOutputStreamMarkerWriter | java $PKG.OutputChecker FileOutputStream.write
