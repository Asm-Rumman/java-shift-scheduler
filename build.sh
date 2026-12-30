#!/usr/bin/env bash
# Build, test or run the project with plain javac (JDK 17 or newer, no other tools).
#   bash build.sh build     compile main and test sources into out/
#   bash build.sh test      build, then run the test suite
#   bash build.sh run       build, then run the sample data
#   bash build.sh clean     delete out/
set -euo pipefail
cd "$(dirname "$0")"

compile() {
  rm -rf out
  mkdir -p out/main out/test
  javac -Xlint:all -d out/main $(find src/main -name '*.java')
  javac -Xlint:all -cp out/main -d out/test $(find src/test -name '*.java')
}

case "${1:-test}" in
  build) compile ;;
  test)  compile; java -cp out/main:out/test shifts.TestRunner ;;
  run)   compile; java -cp out/main shifts.Main data/volunteers.csv data/shifts.csv ;;
  clean) rm -rf out ;;
  *) echo "usage: $0 {build|test|run|clean}" >&2; exit 2 ;;
esac
