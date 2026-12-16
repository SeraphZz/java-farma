@echo off
REM Inicia a instancia portatil do MySQL (nao precisa de administrador)
"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysqld.exe" --datadir="%~dp0mysql-data" --port=3306 --console
