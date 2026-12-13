#!/bin/sh
<<<<<<< HEAD
# Compile and run Emergency SOS (Stage 1). Needs JDK 11+ (javac must work).
=======
# Compile and run Emergency SOS (MySQL + JDBC). Needs JDK 11+ (javac must work).
>>>>>>> 811bce5 (jdbc added)
cd "$(dirname "$0")" || exit 1
mkdir -p out
javac -d out -sourcepath src src/com/sos/Main.java || exit 1
echo "Starting server... open http://localhost:8080"
<<<<<<< HEAD
java -cp out com.sos.Main
=======
java -cp "out:lib/*" com.sos.Main
>>>>>>> 811bce5 (jdbc added)
