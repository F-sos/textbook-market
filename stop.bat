@echo off
chcp 65001 >nul
setlocal

set "FOUND="
for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":8080" ^| findstr "LISTENING"') do (
    set "FOUND=1"
    taskkill /f /pid %%a >nul 2>&1
)

if defined FOUND (
    echo 已停止 校园二手教材交易系统（8080 端口）。
) else (
    echo 8080 端口没有正在运行的服务。
)
pause
