@echo off
for %%I in ("%~dp0backend") do set "SHORT_BACKEND=%%~sfI"
set "MVN=%USERPROFILE%\.m2\wrapper\dists\apache-maven-3.10.2\029671b4cede4cdd1ecdf50317a87c5a891b68e78ab1d012b4086b815835387d\bin\mvn.cmd"
pushd C:\
call "%MVN%" -f "%SHORT_BACKEND%\pom.xml" spring-boot:run -Dspring-boot.run.workingDirectory="%SHORT_BACKEND%"
popd
