FROM gitlab.upb.ro:5050/apd/vmcheker-next-base-image:latest

# Prevent interactive prompts
ENV DEBIAN_FRONTEND=noninteractive

# Update packages and install dependencies
RUN apt-get update && \
    apt-get install -y --no-install-recommends \
        openjdk-25-jdk \
        maven \
        make \
        git \
	    bc \
        ca-certificates && \
    apt-get clean && \
    rm -rf /var/lib/apt/lists/*

# Set JAVA_HOME for JDK 25
ENV JAVA_HOME=/usr/lib/jvm/java-25-openjdk-amd64
ENV PATH="${JAVA_HOME}/bin:${PATH}"

# Verify Java installation
RUN java -version && javac -version

COPY ./checker ${CHECKER_DATA_DIRECTORY}
