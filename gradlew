#!/bin/sh
# Gradle wrapper script for Unix
# Add execution permission: chmod +x gradlew

##############################################################################
# Determine the Java command to use to start the JVM.
##############################################################################
if [ -n "$JAVA_HOME" ] ; then
    JAVACMD="$JAVA_HOME/bin/java"
else
    JAVACMD="java"
fi

##############################################################################
# Setup the command line
##############################################################################
APP_HOME="$(cd "$(dirname "$0")" && pwd)"
GRADLE_OPTS="-Dfile.encoding=UTF-8 -Dorg.gradle.jvmargs=-Xmx2048m"

exec "$JAVACMD" $GRADLE_OPTS \
  -classpath "$APP_HOME/gradle/wrapper/gradle-wrapper.jar" \
  org.gradle.wrapper.GradleWrapperMain "$@"
