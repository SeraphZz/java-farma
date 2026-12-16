@echo off
REM Compila e executa o sistema.
REM Ordem de preferencia para o Maven:
REM   1) tools\apache-maven-3.9.9 (se existir)
REM   2) Maven Wrapper (mvnw.cmd) - baixa o Maven automaticamente
REM   3) mvn no PATH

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

call "%MVN%" javafx:run
