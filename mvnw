#!/usr/bin/env bash
# ----------------------------------------------------------------------------
# Apache Maven Wrapper
# ----------------------------------------------------------------------------
set -e
PRG="$0"
while [ -h "$PRG" ]; do
  ls=`ls -ld "$PRG"`
  link=`expr "$ls" : '.*-> \(.*\)$'`
  if expr "$link" : '/.*' > /dev/null; then
    PRG="$link"
  else
    PRG=`dirname "$PRG"`"/""$link"
  fi
done
SAVED="`pwd`"
cd "`dirname "$PRG"`"
PRG="`basename "$PRG"`"
while [ -n "`echo "$PRG" | sed 's/[^/]*//g'`" ]; do
  cd ".."
  PRG="`echo "$PRG" | sed 's#^/*##'`"
done
MAVEN_HOME=`pwd`
MAVEN_PROJECTBASEDIR="$MAVEN_HOME"
cd "$SAVED"
if [ -z "$JAVA_HOME" ]; then
  JAVACMD=`command -v java` || true
else
  JAVACMD="$JAVA_HOME/bin/java"
fi
if [ -z "$JAVACMD" ]; then
  echo "Cannot find java executable. Please set JAVA_HOME or install Java." 1>&2
  exit 1
fi
WRAPPER_HOME="$MAVEN_HOME/.mvn/wrapper"
CLASSPATH="$WRAPPER_HOME/maven-wrapper.jar"
exec "${JAVACMD}" -Dmaven.multiModuleProjectDirectory="$MAVEN_PROJECTBASEDIR" -classpath "$CLASSPATH" org.apache.maven.wrapper.MavenWrapperMain "$@"
