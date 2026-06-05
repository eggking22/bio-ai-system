// 组卷详情页面脚本

(function() {
    'use strict';

    // 全局状态
    const state = {
        cart: JSON.parse(localStorage.getItem('examCart') || '{"selected_question_ids": []}'),
        questions: []
    };

    // DOM 元素
    const elements = {
        cartCount: document.getElementById('cart-count'),
        questionsList: document.getElementById('questions-list'),
        totalCount: document.getElementById('total-count'),
        easyCount: document.getElementById('easy-count'),
        mediumCount: document.getElementById('medium-count'),
        hardCount: document.getElementById('hard-count'),
        exportModal: document.getElementById('export-modal'),
        examTitle: document.getElementById('exam-title'),
        exportFormat: document.getElementById('export-format')
    };

    // 初始化
    async function init() {
        try {
            await loadQuestions();
            updateUI();
            console.log('组卷页初始化完成');
        } catch (error) {
            console.error('初始化失败:', error);
            showError('加载数据失败，请刷新页面重试');
        }
    }

    // 加载题目详情
    async function loadQuestions() {
        if (state.cart.selected_question_ids.length === 0) {
            state.questions = [];
            return;
        }

        try {
            // 使用重复参数格式，符合 FastAPI List[int] 的要求
            const params = state.cart.selected_question_ids
                .map(id => `question_ids=${encodeURIComponent(id)}`)
                .join('&');

            const response = await fetch(`/api/v1/exams/from-selected?${params}`);
            const data = await response.json();
            state.questions = data.questions || [];
        } catch (error) {
            console.error('加载题目失败:', error);
            throw error;
        }
    }

    // 更新UI
    function updateUI() {
        // 更新购物车数量
        elements.cartCount.textContent = state.cart.selected_question_ids.length;

        // 更新统计
        const easyCount = state.questions.filter(q => q.difficulty === 'easy').length;
        const mediumCount = state.questions.filter(q => q.difficulty === 'medium').length;
        const hardCount = state.questions.filter(q => q.difficulty === 'hard').length;

        elements.totalCount.textContent = state.questions.length;
        elements.easyCount.textContent = easyCount;
        elements.mediumCount.textContent = mediumCount;
        elements.hardCount.textContent = hardCount;

        // 渲染题目列表
        renderQuestionsList();
    }

    // 渲染题目列表
    function renderQuestionsList() {
        if (state.questions.length === 0) {
            elements.questionsList.innerHTML = `
                <div class="empty-state">
                    <div class="empty-state-icon">📝</div>
                    <div class="empty-state-title">还没有选择题目</div>
                    <div class="empty-state-desc">
                        前往<a href="/graph" style="color: #3b82f6; text-decoration: none;">知识图谱</a>选择题目
                    </div>
                </div>
            `;
            return;
        }

        elements.questionsList.innerHTML = state.questions.map((q, index) => `
            <div class="question-card">
                <div class="question-header">
                    <div style="display: flex; align-items: flex-start; flex: 1;">
                        <span class="question-number">${index + 1}.</span>
                        <div style="flex: 1;">
                            <div class="question-content">${escapeHtml(q.content)}</div>
                            <div class="question-meta">
                                <span class="meta-item">
                                    难度:
                                    <span class="difficulty-badge ${q.difficulty}">${getDifficultyText(q.difficulty)}</span>
                                </span>
                                <span class="meta-item">
                                    状态:
                                    <span class="status-badge ${q.review_status}">${getStatusText(q.review_status)}</span>
                                </span>
                                <span class="meta-item">
                                    来源: ${getSourceText(q.source)}
                                </span>
                            </div>
                        </div>
                    </div>
                    <div class="question-actions">
                        <button class="btn btn-outline" onclick="removeQuestion(${q.id})">移除</button>
                    </div>
                </div>
            </div>
        `).join('');
    }

    // 移除题目
    window.removeQuestion = function(questionId) {
        const index = state.cart.selected_question_ids.indexOf(questionId);
        if (index > -1) {
            state.cart.selected_question_ids.splice(index, 1);
            localStorage.setItem('examCart', JSON.stringify(state.cart));

            // 重新加载题目
            loadQuestions().then(() => {
                updateUI();
            });
        }
    };

    // 清空购物车
    window.clearCart = function() {
        if (state.cart.selected_question_ids.length === 0) {
            alert('购物车已经是空的');
            return;
        }

        if (confirm('确定要清空所有已选题目吗？')) {
            state.cart.selected_question_ids = [];
            state.questions = [];
            localStorage.setItem('examCart', JSON.stringify(state.cart));
            updateUI();
        }
    };

    // 显示导出模态框
    window.showExportModal = function() {
        if (state.questions.length === 0) {
            alert('请先选择题目');
            return;
        }
        elements.exportModal.classList.add('show');
        elements.examTitle.focus();
    };

    // 关闭导出模态框
    window.closeExportModal = function() {
        elements.exportModal.classList.remove('show');
    };

    // 导出试卷
    window.exportExam = async function() {
        const title = elements.examTitle.value.trim() || '生物竞赛试卷';
        const format = elements.exportFormat.value;

        try {
            if (format === 'word') {
                // 导出Word（待实现）
                alert('Word导出功能待实现，请联系管理员');
            } else if (format === 'html') {
                // 导出HTML
                exportAsHTML(title);
            }

            closeExportModal();
        } catch (error) {
            console.error('导出失败:', error);
            alert('导出失败，请稍后重试');
        }
    };

    // 导出为HTML
    function exportAsHTML(title) {
        const html = `
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${title}</title>
    <style>
        body {
            font-family: -apple-system, BlinkMacSystemFont, 'PingFang SC', 'Microsoft YaHei', sans-serif;
            max-width: 800px;
            margin: 0 auto;
            padding: 40px 20px;
            line-height: 1.6;
        }
        h1 {
            text-align: center;
            color: #1e293b;
            margin-bottom: 40px;
        }
        .question {
            margin-bottom: 30px;
            padding-bottom: 20px;
            border-bottom: 1px solid #e5e7eb;
        }
        .question-number {
            font-weight: bold;
            color: #3b82f6;
            margin-bottom: 8px;
        }
        .question-content {
            color: #1e293b;
            margin-bottom: 12px;
        }
        .meta {
            font-size: 12px;
            color: #94a3b8;
        }
    </style>
</head>
<body>
    <h1>${title}</h1>
    ${state.questions.map((q, index) => `
        <div class="question">
            <div class="question-number">${index + 1}. (${getDifficultyText(q.difficulty)})</div>
            <div class="question-content">${q.content}</div>
            ${q.explanation ? `<div class="meta">解析：${q.explanation}</div>` : ''}
            ${q.answer ? `<div class="meta">答案：${q.answer}</div>` : ''}
        </div>
    `).join('')}
</body>
</html>`;

        const blob = new Blob([html], { type: 'text/html' });
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = `${title}.html`;
        a.click();
        URL.revokeObjectURL(url);
    }

    // 辅助函数：转义HTML
    function escapeHtml(text) {
        const div = document.createElement('div');
        div.textContent = text;
        return div.innerHTML;
    }

    // 辅助函数：获取难度文本
    function getDifficultyText(difficulty) {
        const map = { easy: '简单', medium: '中等', hard: '困难' };
        return map[difficulty] || difficulty;
    }

    // 辅助函数：获取状态文本
    function getStatusText(status) {
        const map = { approved: '已审核', pending: '待审核', rejected: '已拒绝' };
        return map[status] || status;
    }

    // 辅助函数：获取来源文本
    function getSourceText(source) {
        const map = {
            real_exam: '真题',
            ai_generated: 'AI生成',
            manual: '手动录入',
            word_import: 'Word导入'
        };
        return map[source] || source;
    }

    // 显示错误
    function showError(message) {
        const div = document.createElement('div');
        div.style.cssText = `
            position: fixed;
            top: 50%;
            left: 50%;
            transform: translate(-50%, -50%);
            background: white;
            padding: 24px;
            border-radius: 12px;
            box-shadow: 0 4px 20px rgba(0,0,0,0.15);
            text-align: center;
            z-index: 9999;
        `;
        div.innerHTML = `
            <div style="font-size: 48px; margin-bottom: 12px;">⚠️</div>
            <div style="color: #1e293b; font-weight: 600; margin-bottom: 8px;">出错了</div>
            <div style="color: #64748b;">${message}</div>
        `;
        document.body.appendChild(div);
    }

    // 点击模态框外部关闭
    elements.exportModal.addEventListener('click', (e) => {
        if (e.target === elements.exportModal) {
            closeExportModal();
        }
    });

    // 启动
    init();
})();