#!/bin/sh
# Minimal Gradle wrapper.
# Prefers a Gradle already on PATH (e.g. provided by gradle/actions/setup-gradle);
# otherwise downloads the distribution from gradle-wrapper.properties.
APP_BASE_NAME=$(basename "$0")

if [ -n "$JAVA_HOME" ] && [ -x "$JAVA_HOME/bin/java" ]; then
    JAVACMD="$JAVA_HOME/bin/java"
else
    JAVACMD=java
fi

# If gradle is already available, just delegate to it.
if command -v gradle >/dev/null 2>&1; then
    exec gradle "$@"
fi

GRADLE_USER_HOME="${GRADLE_USER_HOME:-$HOME/.gradle}"
WRAPPER_DIST="$GRADLE_USER_HOME/wrapper/dists"
PROP_FILE="gradle-wrapper.properties"
DIST_URL=$(grep '^distributionUrl=' "$PROP_FILE" 2>/dev/null | cut -d'=' -f2-)
DIST_ZIP=$(basename "$DIST_URL")
DIST_ROOT=$(echo "$DIST_ZIP" | sed 's/-bin.zip$//')
INSTALL_DIR="$WRAPPER_DIST/$DIST_ROOT/$DIST_ROOT"

if [ ! -x "$INSTALL_DIR/bin/gradle" ]; then
    echo "Downloading Gradle distribution: $DIST_URL"
    mkdir -p "$WRAPPER_DIST"
    TMP_ZIP="$WRAPPER_DIST/$DIST_ZIP.part"
    if command -v curl >/dev/null 2>&1; then
        curl -L --retry 3 -o "$TMP_ZIP" "$DIST_URL"
    elif command -v wget >/dev/null 2>&1; then
        wget -q -O "$TMP_ZIP" "$DIST_URL"
    else
        echo "ERROR: neither curl nor wget available to download Gradle" >&2
        exit 1
    fi
    mv "$TMP_ZIP" "$WRAPPER_DIST/$DIST_ZIP"
    if command -v unzip >/dev/null 2>&1; then
        unzip -qo "$WRAPPER_DIST/$DIST_ZIP" -d "$WRAPPER_DIST"
    else
        echo "ERROR: unzip not available" >&2
        exit 1
    fi
    rm -f "$WRAPPER_DIST/$DIST_ZIP"
fi

GRADLE_HOME=$(ls -d "$WRAPPER_DIST/$DIST_ROOT" 2>/dev/null | head -1)
if [ -z "$GRADLE_HOME" ]; then
    echo "ERROR: Gradle installation not found at $INSTALL_DIR" >&2
    exit 1
fi

exec "$GRADLE_HOME/bin/gradle" "$@"
