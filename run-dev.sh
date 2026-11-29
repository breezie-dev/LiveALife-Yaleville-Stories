#!/usr/bin/env bash
# Menjalankan game langsung dari source (butuh JDK 17+ dan Maven).
cd "$(dirname "$0")" && exec mvn -q javafx:run
