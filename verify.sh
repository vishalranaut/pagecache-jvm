#!/usr/bin/env bash
set -euo pipefail
mkdir -p build
java -m jdk.compiler/com.sun.tools.javac.Main -Xlint:all -Werror -d build src/Engine.java test/Checks.java
java -ea -cp build Checks
