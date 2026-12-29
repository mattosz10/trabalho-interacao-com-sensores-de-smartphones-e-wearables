#!/bin/sh

APP_HOME=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd) || exit 1
WRAPPER_DIR="$APP_HOME/gradle/wrapper"
WRAPPER_JAR="$WRAPPER_DIR/gradle-wrapper.jar"
TEMP_JAR="$WRAPPER_JAR.download"
WRAPPER_URL="https://raw.githubusercontent.com/gradle/gradle/v9.6.0/gradle/wrapper/gradle-wrapper.jar"
EXPECTED_SHA256="497c8c2a7e5031f6aa847f88104aa80a93532ec32ee17bdb8d1d2f67a194a9c7"

verify_wrapper() {
    FILE="$1"

    if command -v sha256sum >/dev/null 2>&1; then
        ACTUAL_SHA256=$(sha256sum "$FILE" | awk '{print $1}')
    elif command -v shasum >/dev/null 2>&1; then
        ACTUAL_SHA256=$(shasum -a 256 "$FILE" | awk '{print $1}')
    elif command -v openssl >/dev/null 2>&1; then
        ACTUAL_SHA256=$(openssl dgst -sha256 "$FILE" | awk '{print $NF}')
    else
        echo "Não foi encontrado um utilitário para validar SHA-256." >&2
        return 1
    fi

    [ "$ACTUAL_SHA256" = "$EXPECTED_SHA256" ]
}

mkdir -p "$WRAPPER_DIR" || exit 1

if [ -f "$WRAPPER_JAR" ] && ! verify_wrapper "$WRAPPER_JAR"; then
    echo "O Gradle Wrapper existente não passou na validação. Ele será baixado novamente." >&2
    rm -f "$WRAPPER_JAR"
fi

if [ ! -f "$WRAPPER_JAR" ]; then
    echo "Baixando Gradle Wrapper oficial 9.6.0..."

    if command -v curl >/dev/null 2>&1; then
        curl --fail --location --retry 3 --silent --show-error \
            "$WRAPPER_URL" --output "$TEMP_JAR" || exit 1
    elif command -v wget >/dev/null 2>&1; then
        wget --tries=3 --quiet "$WRAPPER_URL" --output-document="$TEMP_JAR" || exit 1
    else
        echo "Instale curl ou wget para baixar o Gradle Wrapper." >&2
        exit 1
    fi

    if ! verify_wrapper "$TEMP_JAR"; then
        rm -f "$TEMP_JAR"
        echo "O arquivo baixado não corresponde ao SHA-256 oficial do Gradle." >&2
        exit 1
    fi

    mv "$TEMP_JAR" "$WRAPPER_JAR" || exit 1
fi

if [ -n "${JAVA_HOME:-}" ] && [ -x "$JAVA_HOME/bin/java" ]; then
    JAVACMD="$JAVA_HOME/bin/java"
else
    JAVACMD=java
fi

exec "$JAVACMD" ${JAVA_OPTS:-} ${GRADLE_OPTS:-} \
    -Dorg.gradle.appname=gradlew \
    -classpath "$WRAPPER_JAR" \
    org.gradle.wrapper.GradleWrapperMain "$@"
