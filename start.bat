@echo off
chcp 65001 >nul
setlocal
cd /d "%~dp0"

where java >nul 2>nul
if errorlevel 1 (
    echo [错误] 未找到 Java，请先安装 JDK 21 并配置 PATH。
    pause
    exit /b 1
)

where mvn >nul 2>nul
if errorlevel 1 (
    echo [错误] 未找到 Maven，请先安装 Maven 3.9+ 并配置 PATH。
    pause
    exit /b 1
)

echo [1/2] 正在构建项目...
call mvn -q -DskipTests package
if errorlevel 1 (
    echo [错误] 构建失败，请检查 Maven 输出。
    pause
    exit /b 1
)

echo [2/2] 正在启动 校园二手教材交易系统...
start "textbook-market" /min cmd /c "java -jar target\textbook-market.jar > app.log 2>&1"
ping -n 3 127.0.0.1 >nul

echo.
echo 启动完成，请访问 http://localhost:8080
echo 运行日志：app.log
echo 停止服务：stop.bat
pause
