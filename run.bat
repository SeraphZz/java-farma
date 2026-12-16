@echo off
REM Compila e executa o sistema
REM Usa o JDK/Maven do sistema (JAVA_HOME) quando disponiveis;
REM caso contrario, usa os portateis em tools\.

if not defined JAVA_HOME (
    if exist "C:\Program Files\Java\jdk-17" (
        set "JAVA_HOME=C:\Program Files\Java\jdk-17"
    ) else if exist "%~dp0tools\jdk-17.0.2" (
        set "JAVA_HOME=%~dp0tools\jdk-17.0.2"
    )
)

if exist "%~dp0tools\apache-maven-3.9.9\bin\mvn.cmd" (
    set "MVN=%~dp0tools\apache-maven-3.9.9\bin\mvn.cmd"
) else (
    set "MVN=mvn"
)

call "%MVN%" javafx:run
