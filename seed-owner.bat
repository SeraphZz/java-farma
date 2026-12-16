@echo off
REM Cria o usuario dono inicial (executar uma vez, com o MySQL rodando).
REM Ordem de preferencia para o Maven: tools\ -> mvnw.cmd -> mvn no PATH.

if not defined JAVA_HOME (
    if exist "C:\Program Files\Java\jdk-17" (
        set "JAVA_HOME=C:\Program Files\Java\jdk-17"
    ) else if exist "%~dp0tools\jdk-17.0.2" (
        set "JAVA_HOME=%~dp0tools\jdk-17.0.2"
    )
)

if exist "%~dp0tools\apache-maven-3.9.9\bin\mvn.cmd" (
    set "MVN=%~dp0tools\apache-maven-3.9.9\bin\mvn.cmd"
) else if exist "%~dp0mvnw.cmd" (
    set "MVN=%~dp0mvnw.cmd"
) else (
    set "MVN=mvn"
)

call "%MVN%" -q compile
call "%MVN%" -q dependency:build-classpath "-Dmdep.outputFile=cp.txt"
set /p DEPS=<cp.txt
"%JAVA_HOME%\bin\java.exe" -cp "%~dp0target\classes;%DEPS%" com.farmacia.util.SeedInicial
