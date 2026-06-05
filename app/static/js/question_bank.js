// 题库总览页面脚本

(function() {
    'use strict';

    // 全局状态
    const state = {
        questions: [],
        currentPage: 1,
        pageSize: 20,
        total: 0,
        filters: {
            keyword: '',
            status: '',
            difficulty: ''
        },
        cart: JSON.parse(localStorage.getItem('examCart') || '{"selected_question_ids": []}')
    };

    // DOM 元素
    const elements = {
        questionsList: document.getElementById('questions-list'),
        paginationInfo: document.getElementById('pagination-info'),
        pagination: document.getElementById('pagination'),
        keywordInput: document.getElementById('keyword-input'),
        statusSelect: document.getElementById('status-select'),
        difficultySelect: document.getElementById('difficulty-select')
    };

    // 初始化
    async function init() {
        try {
            await loadQuestions();
            renderPagination();
            console.log('题库页初始化完成');
        } catch (error) {
            console.error('初始化失败:', error);
            showError('加载数据失败，请刷新页面重试');
        }
    }

    // 加载题目列表
    async function loadQuestions() {
        try {
            elements.questionsList.innerHTML = `
                <div class="loading">
                    <div class="spinner"></div>
                </div>
            `;

            const params = new URLSearchParams({
                keyword: state.filters.keyword,
                limit: state.pageSize,
                offset: (state.currentPage - 1) * state.pageSize
            });

            // 添加状态筛选
            if (state.filters.status) {
                params.append('status', state.filters.status);
            }

            const response = await fetch(`/api/v1/questions/all?${params}`);
            const data = await response.json();

            state.questions = data.data || [];
            state.total = data.total || 0;

            renderQuestionsList();
            renderPagination();
        } catch (error) {
            console.error('加载题目失败:', error);
            elements.questionsList.innerHTML = `
                <div class="empty-state">
                    <div class="empty-state-icon">⚠️</div>
                    <div class="empty-state-title">加载失败</div>
                    <div class="empty-state-desc">请稍后重试</div>
                </div>
            `;
        }
    }

    // 渲染题目列表
    function renderQuestionsList() {
        if (state.questions.length === 0) {
            elements.questionsList.innerHTML = `
                <div class="empty-state">
                    <div class="empty-state-icon">📝</div>
                    <div class="empty-state-title">暂无题目</div>
                    <div class="empty-state-desc">尝试调整筛选条件或添加新题目</div>
                </div>
            `;
            return;
        }

        elements.questionsList.innerHTML = state.questions.map(q => `
            <div class="question-card">
                <div class="question-header">
                    <div style="display: flex; align-items: flex-start; flex: 1;">
                        <span class="question-id">#${q.id}</span>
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
                                ${q.source_file ? `
                                    <span class="meta-item">
                                        文件: ${q.source_file}
                                    </span>
                                ` : ''}
                            </div>
                        </div>
                    </div>
                    <div class="question-actions">
                        <button class="btn btn-sm btn-outline"
                                onclick="viewQuestion(${q.id})">查看详情</button>
                        <button class="btn btn-sm btn-primary"
                                onclick="toggleCart(${q.id})">
                            ${state.cart.selected_question_ids.includes(q.id) ? '移除' : '加入组卷'}
                        </button>
                    </div>
                </div>
            </div>
        `).join('');
    }

    // 渲染分页
    function renderPagination() {
        elements.paginationInfo.textContent = `共 ${state.total} 道题`;

        const totalPages = Math.ceil(state.total / state.pageSize);
        if (totalPages <= 1) {
            elements.pagination.innerHTML = '';
            return;
        }

        let html = `
            <button class="page-btn" onclick="changePage(${state.currentPage - 1})"
                    ${state.currentPage === 1 ? 'disabled' : ''}>上一页</button>
        `;

        // 简化版分页：显示当前页和前后各一页
        const startPage = Math.max(1, state.currentPage - 1);
        const endPage = Math.min(totalPages, state.currentPage + 1);

        for (let i = startPage; i <= endPage; i++) {
            html += `
                <button class="page-btn ${i === state.currentPage ? 'active' : ''}"
                        onclick="changePage(${i})">${i}</button>
            `;
        }

        html += `
            <button class="page-btn" onclick="changePage(${state.currentPage + 1})"
                    ${state.currentPage === totalPages ? 'disabled' : ''}>下一页</button>
        `;

        elements.pagination.innerHTML = html;
    }

    // 切换页面
    window.changePage = function(page) {
        if (page < 1) return;
        const totalPages = Math.ceil(state.total / state.pageSize);
        if (page > totalPages) return;

        state.currentPage = page;
        loadQuestions();
    };

    // 搜索题目
    window.searchQuestions = function() {
        state.filters.keyword = elements.keywordInput.value.trim();
        state.filters.status = elements.statusSelect.value;
        state.filters.difficulty = elements.difficultySelect.value;
        state.currentPage = 1;
        loadQuestions();
    };

    // 重置筛选
    window.resetFilters = function() {
        elements.keywordInput.value = '';
        elements.statusSelect.value = '';
        elements.difficultySelect.value = '';
        state.filters = {
            keyword: '',
            status: '',
            difficulty: ''
        };
        state.currentPage = 1;
        loadQuestions();
    };

    // 查看题目详情
    window.viewQuestion = function(questionId) {
        window.open(`/review/detail-page/${questionId}`, '_blank');
    };

    // 切换购物车
    window.toggleCart = function(questionId) {
        const index = state.cart.selected_question_ids.indexOf(questionId);
        if (index > -1) {
            state.cart.selected_question_ids.splice(index, 1);
        } else {
            state.cart.selected_question_ids.push(questionId);
        }

        // 保存到localStorage
        localStorage.setItem('examCart', JSON.stringify(state.cart));

        // 重新渲染
        renderQuestionsList();
    };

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

    // 绑定事件
    elements.keywordInput.addEventListener('keypress', (e) => {
        if (e.key === 'Enter') {
            searchQuestions();
        }
    });

    // 启动
    init();
})();