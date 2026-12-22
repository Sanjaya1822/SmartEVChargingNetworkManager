#!/bin/sh
cd "$(dirname "$0")" && mvn -q compile exec:java
