#!/bin/sh
set -eu
cd "$(dirname "$0")"
build=$(mktemp -d)
trap 'rm -rf "$build"' EXIT HUP INT TERM
javac --release 8 -Xlint:all,-options -Werror -d "$build" src/com/goreecloud/calculator/math/MathEngine.java
javac -Xlint:all -Werror -cp "$build" -d "$build" test/com/goreecloud/calculator/math/EngineTest.java
java -Xmx128m -cp "$build" com.goreecloud.calculator.math.EngineTest
