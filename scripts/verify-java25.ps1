$ErrorActionPreference = "Stop"

Write-Host "Checking active Java toolchain..."
java -version
javac -version
mvn -version

$javaVersion = (java -version 2>&1 | Select-Object -First 1).ToString()
if ($javaVersion -notmatch '"25') {
    throw "Java 25 is required. Active runtime: $javaVersion"
}

Write-Host "Java 25 toolchain check passed."
