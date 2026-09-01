@echo off
setlocal enabledelayedexpansion
title CardosOS

REM Arranca o CardosOS inteiro: base de dados, back-end e front-end.
REM Corre a partir da pasta do proprio ficheiro, seja de onde for chamado.
cd /d "%~dp0"

echo.
echo   CardosOS
echo   ========
echo.

REM ---------------------------------------------------------------- verificacoes
if not exist ".env" (
    echo   [ERRO] Falta o ficheiro .env na raiz do projeto.
    echo          Copia o .env.example e preenche as chaves.
    echo.
    pause
    exit /b 1
)

docker info >nul 2>&1
if errorlevel 1 (
    echo   [ERRO] O Docker Desktop nao esta a responder.
    echo          Abre o Docker Desktop, espera que fique verde, e corre outra vez.
    echo.
    pause
    exit /b 1
)

REM ------------------------------------------------------- base de dados e API
echo   [1/4] Base de dados e back-end...
docker compose up -d --build backend
if errorlevel 1 (
    echo.
    echo   [ERRO] O docker compose falhou. O erro esta acima.
    echo.
    pause
    exit /b 1
)

REM O container arranca em segundos mas o Spring demora mais: sem esta espera, o
REM front-end abria e mostrava "fonte indisponivel" ate alguem recarregar.
echo   [2/4] A espera que o back-end responda...
set TENTATIVAS=0
:esperar
curl -s -f -o nul -m 3 http://localhost:8080/actuator/health
if not errorlevel 1 goto pronto
set /a TENTATIVAS+=1
if !TENTATIVAS! GEQ 60 (
    echo.
    echo   [ERRO] O back-end nao respondeu em 2 minutos.
    echo          Ve o que se passou com:  docker compose logs backend
    echo.
    pause
    exit /b 1
)
REM ping em vez de timeout: o timeout rebenta com stdin redirecionado.
ping -n 3 127.0.0.1 >nul
goto esperar

:pronto
echo         back-end pronto.

REM ---------------------------------------------------------------- front-end
if not exist "frontend\node_modules" (
    echo   [3/4] Primeira vez: a instalar as dependencias do front-end...
    call npm install --prefix frontend
    if errorlevel 1 (
        echo   [ERRO] O npm install falhou.
        pause
        exit /b 1
    )
) else (
    echo   [3/4] Dependencias do front-end ja instaladas.
)

REM Janela propria: o servidor de desenvolvimento fica a correr e escreve os
REM pedidos. Fechar essa janela para o site; esta pode fechar-se a vontade.
echo   [4/4] A arrancar o front-end numa janela nova...
start "CardosOS - front-end" cmd /k "npm run dev --prefix frontend"

REM O Next demora uns segundos a compilar a primeira pagina.
ping -n 9 127.0.0.1 >nul
start "" http://localhost:3000

echo.
echo   Tudo a correr:
echo.
echo     Site      http://localhost:3000
echo     API       http://localhost:8080
echo     Painel    http://localhost:3000/admin
echo.
echo   Para parar:
echo     - fecha a janela "CardosOS - front-end"
echo     - e corre:  docker compose down
echo.
pause
