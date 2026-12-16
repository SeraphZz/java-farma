@echo off
REM Inicia o MySQL local.
REM Tenta primeiro o servico oficial MySQL80; se nao houver privilegio,
REM sobe a instancia portatil (datadir em mysql-data\).

set "MYSQLD=C:\Program Files\MySQL\MySQL Server 8.0\bin\mysqld.exe"
set "DATADIR=%~dp0mysql-data"

REM 1) Tenta o servico oficial
sc query MySQL80 >nul 2>&1
if not errorlevel 1 (
    net start MySQL80 >nul 2>&1
    if not errorlevel 1 (
        echo Servico MySQL80 iniciado.
        exit /b 0
    )
    echo Nao foi possivel iniciar o servico MySQL80 ^(requer administrador^). Tentando instancia portatil...
)

REM 2) Instancia portatil
if not exist "%DATADIR%" (
    echo Inicializando datadir portatil em "%DATADIR%"...
    "%MYSQLD%" --initialize-insecure --datadir="%DATADIR%" --basedir="C:\Program Files\MySQL\MySQL Server 8.0"
)

echo Subindo MySQL portatil na porta 3306...
"%MYSQLD%" --datadir="%DATADIR%" --port=3306 --console
