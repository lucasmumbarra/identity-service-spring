#!/usr/bin/env sh

# Simplified Gradle wrapper startup script (POSIX).
#
# This repository targets Windows, but keeping this file makes the project
# runnable in CI and on Unix-like systems as well.

set -eu

APP_HOME=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd -P)

CLASSPATH="$APP_HOME/gradle/wrapper/gradle-wrapper.jar"

exec "${JAVA_HOME:-}/bin/java" ${JAVA_OPTS:-} ${GRADLE_OPTS:-} \
  "-Dorg.gradle.appname=gradlew" \
  -classpath "$CLASSPATH" \
  org.gradle.wrapper.GradleWrapperMain "$@"

