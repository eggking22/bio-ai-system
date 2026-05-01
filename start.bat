@echo off
REM 快速启动脚本（Windows）

echo ==========================================
echo   生物竞赛AI教辅系统 - 快速启动
echo ==========================================
echo.

REM 检查Python
python --version >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ Python未安装，请先安装Python 3.9+
    pause
    exit /b 1
)

echo ✓ Python版本:
python --version
echo.

REM 检查.env文件
if not exist .env (
    echo.
    echo ⚠️  未找到.env文件，正在创建...
    (
        echo ZHIPUAI_API_KEY=your_api_key_here
        echo NEO4J_URI=bolt://localhost:7687
        echo NEO4J_USERNAME=neo4j
        echo NEO4J_PASSWORD=neo4j
        echo APP_ENV=development
        echo APP_DEBUG=True
    ) > .env
    echo ✓ 已创建.env文件，请配置ZHIPUAI_API_KEY
    echo.
    pause
)

REM 安装依赖
echo.
echo 正在检查依赖...
pip install -q -r requirements.txt
if %errorlevel% neq 0 (
    echo ❌ 依赖安装失败
    pause
    exit /b 1
)
echo ✓ 依赖检查完成

REM 导入知识节点
echo.
set /p import_nodes="是否导入知识节点？(y/n): "
if /i "%import_nodes%"=="y" (
    echo 正在导入知识节点...
    python scripts/import_nodes.py
)

REM 启动服务
echo.
echo ==========================================
echo   启动服务...
echo ==========================================
echo.
echo 服务地址: http://localhost:8000
echo API文档: http://localhost:8000/docs
echo.
echo 按Ctrl+C停止服务
echo.

python -m uvicorn app.main:app --reload --host 0.0.0.0 --port 8000
