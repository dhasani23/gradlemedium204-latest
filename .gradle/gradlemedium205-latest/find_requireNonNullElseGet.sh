#!/bin/bash
cd /home/hcchavan/output/work/gradlemedium205
find . -type f -name "*.java" -exec grep -l "requireNonNullElseGet" {} \;