#!/bin/bash
# 快速启动脚本

echo "=========================================="
echo "  生物竞赛AI教辅系统 - 快速启动"
echo "=========================================="
echo ""

# 检查Python
if ! command -v python3 &> /dev/null; then
    echo "❌ Python3未安装，请先安装Python 3.9+"
    exit 1
fi

echo "✓ Python版本: $(python3 --version)"

# 检查.env文件
if [ ! -f .env ]; then
    echo ""
    echo "⚠️  未找到.env文件，正在创建..."
    cat > .env << EOF
ZHIPUAI_API_KEY=your_api_key_here
NEO4J_URI=bolt://localhost:7687
NEO4J_USERNAME=neo4j
NEO4J_PASSWORD=neo4j
APP_ENV=development
APP_DEBUG=True
EOF
    echo "✓ 已创建.env文件，请配置ZHIPUAI_API_KEY"
    echo ""
    read -p "按Enter继续..."
fi

# 安装依赖
echo ""
echo "正在检查依赖..."
pip3 install -q -r requirements.txt
if [ $? -ne 0 ]; then
    echo "❌ 依赖安装失败"
    exit 1
fi
echo "✓ 依赖检查完成"

# 导入知识节点
echo ""
read -p "是否导入知识节点？(y/n): " import_nodes
if [ "$import_nodes" = "y" ] || [ "$import_nodes" = "Y" ]; then
    echo "正在导入知识节点..."
    python3 scripts/import_nodes.py
fi

# 启动服务
echo ""
echo "=========================================="
echo "  启动服务..."
echo "=========================================="
echo ""
echo "服务地址: http://localhost:8000"
echo "API文档: http://localhost:8000/docs"
echo ""
echo "按Ctrl+C停止服务"
echo ""

python3 -m uvicorn app.main:app --reload --host 0.0.0.0 --port 8000
