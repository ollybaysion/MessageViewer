#!/bin/sh
# Maven Wrapper script - downloads and runs Maven
set -e

MAVEN_HOME="${HOME}/.m2/wrapper/dists/apache-maven-3.9.6"
MAVEN_CMD="${MAVEN_HOME}/bin/mvn"

if [ ! -f "$MAVEN_CMD" ]; then
    echo "Downloading Maven 3.9.6..."
    mkdir -p "$MAVEN_HOME"
    DIST_URL="https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.6/apache-maven-3.9.6-bin.tar.gz"
    if command -v curl > /dev/null; then
        curl -fsSL "$DIST_URL" | tar xz -C "$MAVEN_HOME" --strip-components=1
    elif command -v wget > /dev/null; then
        wget -qO- "$DIST_URL" | tar xz -C "$MAVEN_HOME" --strip-components=1
    else
        echo "Error: curl or wget is required to download Maven" >&2
        exit 1
    fi
fi

exec "$MAVEN_CMD" "$@"
