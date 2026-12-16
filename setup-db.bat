@echo off
REM Cria o banco (schema) e o usuario dono inicial.
REM Requer o MySQL rodando em localhost:3306 (servico oficial ou start-mysql.bat).

setlocal
set "MYSQL=C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
if not exist "%MYSQL%" (
    echo [ERRO] mysql.exe nao encontrado em "%MYSQL%".
    echo Ajuste a variavel MYSQL neste script para o caminho do seu MySQL.
    pause
    exit /b 1
)

echo Criando o banco de dados (schema)...
"%MYSQL%" -u root -proot123 -h 127.0.0.1 -P 3306 < "%~dp0src\main\resources\db\schema.sql"
if errorlevel 1 (
    echo [ERRO] Falha ao criar o schema. Verifique se o MySQL esta rodando e as credenciais em db.properties.
    pause
    exit /b 1
)

echo Criando o usuario dono inicial...
call "%~dp0seed-owner.bat"

echo.
echo Banco configurado com sucesso.
echo Credenciais do dono: dono@farmacia.com / dono123
pause
