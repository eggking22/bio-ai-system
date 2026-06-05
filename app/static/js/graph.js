    // 知识图谱可视化脚本

    (function() {
        'use strict';

        // 全局状态
        const state = {
            nodes: [],
            links: [],
            simulation: null,
            svg: null,
            g: null,
            zoom: null,
            expandedNodes: new Set(JSON.parse(localStorage.getItem('graphExpandedNodes') || '[]')),  // 持久化展开状态
            selectedNodeId: null,      // 当前选中的节点
            visibleRelations: {
                belongs_to: true,
                related: true,
                prerequisite: false
            },                                  
            cart: JSON.parse(localStorage.getItem('examCart') || '{"selected_question_ids": []}'),
            currentFilter: 'all',      // 当前题目筛选状态
            nodeLevels: {
                0: { radius: 40, fontSize: 14, color: '#1e293b' },   // domain
                1: { radius: 28, fontSize: 12, color: '#3b82f6' },   // 章
                2: { radius: 20, fontSize: 11, color: '#93c5fd' },   // 节
                3: { radius: 14, fontSize: 10, color: '#bfdbfe' }    // 小节
            }
        };

        // 颜色映射（按domain名称）
        const domainColors = {
            '生物化学': '#93c5fd',
            '细胞生物学': '#86efac',
            '遗传学': '#c4b5fd',
            '植物生理学': '#fdba74',
            '分子生物学': '#67e8f9',
            '动物生理学': '#fca5a5',
            '生态学': '#fde047',
            '植物学': '#fbbf24',
            '动物学': '#f87171',
            '微生物学': '#fb923c',
            '生理学': '#a78bfa',
            '脊椎动物比较解剖学': '#e879f9'
        };

        // DOM 元素
        const elements = {
            svg: document.getElementById('graph-svg'),
            drawer: document.getElementById('question-drawer'),
            closeDrawerBtn: document.getElementById('close-drawer'),
            searchInput: document.getElementById('node-search'),
            searchDropdown: document.getElementById('search-dropdown'),
            drawerTitle: document.getElementById('drawer-title'),
            drawerPath: document.getElementById('drawer-path'),
            drawerCount: document.getElementById('drawer-count'),
            drawerContent: document.getElementById('drawer-content'),
            cartCount: document.getElementById('cart-count'),
            legend: document.getElementById('legend')
        };

        // 初始化
        async function init() {
            try {
                // 显示加载动画
                showLoading('正在加载图谱数据...');

                // 加载图谱数据
                const response = await fetch('/api/v1/graph/data');

                if (!response.ok) {
                    throw new Error(`HTTP ${response.status}: ${response.statusText}`);
                }

                const data = await response.json();

                if (!data.nodes || !data.links) {
                    throw new Error('返回数据格式不正确');
                }

                state.nodes = data.nodes.map(n => ({
                    ...n,
                    x: 0,
                    y: 0,
                    vx: 0,
                    vy: 0
                }));

                state.links = data.links.map(l => ({
                    ...l,
                    id: `${l.source}-${l.target}`
                }));

                // 初始化SVG
                initGraph();

                // 自动展开所有学科节点（level 0），使图谱可见
                if (state.expandedNodes.size === 0) {
                    state.nodes.forEach(node => {
                        if (node.level === 0) {
                            state.expandedNodes.add(node.id);
                        }
                    });

                    // 保存展开状态到 localStorage
                    localStorage.setItem('graphExpandedNodes', JSON.stringify([...state.expandedNodes]));

                    console.log(`✓ 自动展开 ${state.expandedNodes.size} 个学科节点`);
                }

                // 添加调试日志
                const { nodes: visibleNodes, links: visibleLinks } = getVisibleData();

                console.log('📊 图谱初始化统计：');
                console.log(`  总节点数：${state.nodes.length}`);
                console.log(`  总边数：${state.links.length}`);
                console.log(`  可见节点数：${visibleNodes.length}`);
                console.log(`  可见边数：${visibleLinks.length}`);
                console.log(`  展开的节点：${[...state.expandedNodes].join(', ')}`);
                console.log(`  Level 0 节点数：${state.nodes.filter(n => n.level === 0).length}`);
                console.log(`  Level 1 节点数：${state.nodes.filter(n => n.level === 1).length}`);

                updateGraph();

                // 绑定事件
                bindEvents();

                // 更新购物车数量
                updateCartCount();

                // 隐藏加载动画
                hideLoading();

                console.log('图谱初始化完成');
            } catch (error) {
                console.error('初始化失败:', error);
                hideLoading();
                showError(`加载图谱数据失败: ${error.message}`);
            }
        }

        // 初始化图谱
        function initGraph() {
            const width = window.innerWidth;
            const height = window.innerHeight;

            state.svg = d3.select('#graph-svg')
                .attr('width', width)
                .attr('height', height);

            // 创建缩放行为
            state.zoom = d3.zoom()
                .scaleExtent([0.2, 5])
                .on('zoom', (event) => {
                    state.g.attr('transform', event.transform);
                });

            state.svg.call(state.zoom);

            // 创建主分组
            state.g = state.svg.append('g');

            // 创建力导向模拟
            state.simulation = d3.forceSimulation(state.nodes)
                .force('link', d3.forceLink(state.links).id(d => d.id).distance(120))
                .force('charge', d3.forceManyBody().strength(d => {
                    if (d.level === 0) return -1500;
                    if (d.level === 1) return -800;
                    return -400;
                }))
                .force('center', d3.forceCenter(width / 2, height / 2))
                .force('collision', d3.forceCollide().radius(d => state.nodeLevels[d.level].radius + 5));
        }

        // 获取可见的节点和边
        function getVisibleData() {
            // 确定哪些节点应该可见
            const visibleNodeIds = new Set();

            state.nodes.forEach(node => {
                if (node.level === 0) {
                    // domain节点始终可见
                    visibleNodeIds.add(node.id);
                } else if (node.level === 1) {
                    // level 1节点如果父节点被展开则可见
                    const parentDomain = `domain_${node.domain}`;
                    if (state.expandedNodes.has(parentDomain)) {
                        visibleNodeIds.add(node.id);
                    }
                } else if (node.level === 2) {
                    // level 2节点如果父level 1节点被展开则可见
                    const parentLevel1 = findParentNode(node, 1);
                    if (parentLevel1 && state.expandedNodes.has(parentLevel1.id)) {
                        visibleNodeIds.add(node.id);
                    }
                } else if (node.level === 3) {
                    // level 3节点如果父level 2节点被展开则可见
                    const parentLevel2 = findParentNode(node, 2);
                    if (parentLevel2 && state.expandedNodes.has(parentLevel2.id)) {
                        visibleNodeIds.add(node.id);
                    }
                }
            });

            // 确定哪些边应该可见
            const visibleLinks = state.links.filter(link => {
                // 检查关系类型是否可见
                if (!state.visibleRelations[link.type]) {
                    return false;
                }

                // 获取source和target的ID（可能是对象或字符串）
                const sourceId = typeof link.source === 'object' ? link.source.id : link.source;
                const targetId = typeof link.target === 'object' ? link.target.id : link.target;

                // 检查两端节点是否可见
                return visibleNodeIds.has(sourceId) && visibleNodeIds.has(targetId);
            });

            const visibleNodes = state.nodes.filter(node => visibleNodeIds.has(node.id));

            return { nodes: visibleNodes, links: visibleLinks };
        }

        // 查找父节点
        function findParentNode(node, parentLevel) {
            return state.nodes.find(n => {
                if (n.level !== parentLevel) return false;
                if (node.level === 1 && parentLevel === 0) {
                    return n.id === `domain_${node.domain}`;
                }
                if (node.level === 2 && parentLevel === 1) {
                    return n.domain === node.domain && n.chapter === node.chapter;
                }
                if (node.level === 3 && parentLevel === 2) {
                    return n.domain === node.domain &&
                        n.chapter === node.chapter &&
                        n.section_code.startsWith(node.section_code.split('.')[0]);
                }
                return false;
            });
        }

        // 更新图谱
        function updateGraph() {
            const { nodes: visibleNodes, links: visibleLinks } = getVisibleData();

            // 更新模拟
            state.simulation.nodes(visibleNodes);

            // 更新边数据
            const linkForce = state.simulation.force('link');
            if (linkForce) {
                linkForce.links(visibleLinks);
            }

            // 绘制边
            const link = state.g.selectAll('.link')
                .data(visibleLinks, d => d.id);

            link.exit()
                .transition()
                .duration(300)
                .style('opacity', 0)
                .remove();

            const linkEnter = link.enter()
                .append('line')
                .attr('class', 'link')
                .attr('class', d => `link ${d.type}`)
                .style('opacity', 0);

            link.merge(linkEnter)
                .transition()
                .duration(300)
                .style('opacity', 1);

            // 绘制节点
            const node = state.g.selectAll('.node')
                .data(visibleNodes, d => d.id);

            node.exit()
                .transition()
                .duration(300)
                .style('opacity', 0)
                .remove();

            const nodeEnter = node.enter()
                .append('g')
                .attr('class', 'node')
                .style('opacity', 0)
                .on('click', handleNodeClick)
                .on('dblclick', handleNodeDoubleClick);

            nodeEnter.append('circle')
                .attr('r', d => state.nodeLevels[d.level].radius)
                .attr('fill', d => getNodeColor(d));

            nodeEnter.append('text')
                .text(d => truncateText(d.name, d))
                .attr('dy', d => state.nodeLevels[d.level].radius + 14)
                .attr('font-size', d => state.nodeLevels[d.level].fontSize);

            node.merge(nodeEnter)
                .transition()
                .duration(300)
                .style('opacity', 1)
                .select('circle')
                .attr('r', d => state.nodeLevels[d.level].radius)
                .attr('fill', d => getNodeColor(d));

            // 更新模拟
            state.simulation.alpha(1).restart();

            // 每帧更新位置
            state.simulation.on('tick', () => {
                state.g.selectAll('.link')
                    .attr('x1', d => d.source.x)
                    .attr('y1', d => d.source.y)
                    .attr('x2', d => d.target.x)
                    .attr('y2', d => d.target.y);

                state.g.selectAll('.node')
                    .attr('transform', d => `translate(${d.x},${d.y})`);
            });
        }

        // 获取节点颜色
        function getNodeColor(node) {
            if (node.level === 0) {
                return domainColors[node.name] || '#1e293b';
            }
            // 子节点使用同domain的浅色系
            const baseColor = domainColors[node.domain] || '#3b82f6';
            if (node.level === 1) return baseColor;
            if (node.level === 2) return lightenColor(baseColor, 20);
            return lightenColor(baseColor, 40);
        }

        // 截断文本
        function truncateText(text, node) {
            const maxLength = node.level === 0 ? 20 : node.level === 1 ? 15 : 10;
            if (text.length <= maxLength) return text;
            return text.substring(0, maxLength) + '...';
        }

        // 颜色淡化
        function lightenColor(color, percent) {
            // 简单的颜色淡化实现
            const num = parseInt(color.replace('#', ''), 16);
            const amt = Math.round(2.55 * percent);
            const R = (num >> 16) + amt;
            const G = (num >> 8 & 0x00FF) + amt;
            const B = (num & 0x0000FF) + amt;
            return '#' + (0x1000000 +
                (R < 255 ? R < 1 ? 0 : R : 255) * 0x10000 +
                (G < 255 ? G < 1 ? 0 : G : 255) * 0x100 +
                (B < 255 ? B < 1 ? 0 : B : 255)
            ).toString(16).slice(1);
        }

        // 节点单击事件 - 显示题目抽屉
        function handleNodeClick(event, d) {
            event.stopPropagation();

            // 如果是 domain 节点，提示用户双击展开
            if (d.level === 0) {
                alert(`"${d.name}" 是学科分类节点\n\n双击可以展开该学科下的章节\n单击查看该学科的所有题目`);
            }

            showNodeQuestions(d);
        }

        // 节点双击事件 - 展开/收起子节点
        function handleNodeDoubleClick(event, d) {
            event.stopPropagation();

            if (state.expandedNodes.has(d.id)) {
                // 收起
                state.expandedNodes.delete(d.id);
                console.log(`收起节点: ${d.name}`);
            } else {
                // 展开
                state.expandedNodes.add(d.id);
                console.log(`展开节点: ${d.name}`);
            }

            // 保存展开状态到 localStorage
            localStorage.setItem('graphExpandedNodes', JSON.stringify([...state.expandedNodes]));

            updateGraph();
        }

        // 显示节点题目
        async function showNodeQuestions(node) {
            state.selectedNodeId = node.id;

            // 更新抽屉标题
            elements.drawerTitle.textContent = node.name;
            elements.drawerPath.textContent = node.path ? node.path.join(' / ') : node.domain;
            elements.drawerCount.textContent = '加载中...';

            // 显示抽屉
            elements.drawer.classList.add('show');

            try {
                // 获取题目列表
                const url = `/api/v1/nodes/${node.id}/questions?status=${state.currentFilter !== 'all' ? state.currentFilter : ''}`;
                const response = await fetch(url);
                const data = await response.json();

                // 更新路径（如果API返回了路径）
                if (data.node && data.node.path) {
                    elements.drawerPath.textContent = data.node.path.join(' / ');
                }

                // 更新数量
                elements.drawerCount.textContent = `共 ${data.questions.length} 道题`;

                // 渲染题目卡片
                renderQuestionCards(data.questions);
            } catch (error) {
                console.error('加载题目失败:', error);
                elements.drawerCount.textContent = '加载失败';
                elements.drawerContent.innerHTML = '<div class="empty-state">加载题目失败，请稍后重试</div>';
            }
        }

        // 渲染题目卡片
        function renderQuestionCards(questions) {
            if (questions.length === 0) {
                elements.drawerContent.innerHTML = `
                    <div class="empty-state">
                        <div class="empty-state-icon">📝</div>
                        <p>暂无题目</p>
                    </div>
                `;
                return;
            }

            elements.drawerContent.innerHTML = questions.map(q => `
                <div class="question-card">
                    <div class="checkbox-wrapper" style="margin-bottom: 8px;">
                        <input type="checkbox"
                            id="question-${q.id}"
                            ${state.cart.selected_question_ids.includes(q.id) ? 'checked' : ''}
                            onchange="toggleCart(${q.id})">
                        <label for="question-${q.id}">加入组卷</label>
                    </div>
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
                    <div class="question-actions">
                        <button class="btn btn-outline" onclick="showQuestionDetail(${q.id})">查看详情</button>
                        <button class="btn btn-primary" onclick="toggleCart(${q.id})">
                            ${state.cart.selected_question_ids.includes(q.id) ? '移除' : '加入组卷'}
                        </button>
                    </div>
                </div>
            `).join('');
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

            // 更新UI
            updateCartCount();

            // 重新渲染题目卡片
            if (state.selectedNodeId) {
                const node = state.nodes.find(n => n.id === state.selectedNodeId);
                if (node) {
                    showNodeQuestions(node);
                }
            }
        };

        // 更新购物车数量
        function updateCartCount() {
            elements.cartCount.textContent = state.cart.selected_question_ids.length;
        }

        // 显示题目详情（简化版，实际可以弹出模态框）
        window.showQuestionDetail = function(questionId) {
            console.log('查看题目详情:', questionId);
            alert('题目详情功能待实现，题目ID: ' + questionId);
        };

        // 搜索节点
        async function searchNodes(keyword) {
            if (keyword.length < 1) {
                elements.searchDropdown.classList.remove('show');
                return;
            }

            try {
                const response = await fetch(`/api/v1/nodes/search?q=${encodeURIComponent(keyword)}&limit=10`);
                const results = await response.json();

                if (results.length === 0) {
                    elements.searchDropdown.innerHTML = `
                        <div class="search-item">
                            <div class="search-item-name">未找到相关节点</div>
                        </div>
                    `;
                } else {
                    elements.searchDropdown.innerHTML = results.map(r => `
                        <div class="search-item" data-node-id="${r.id}">
                            <div class="search-item-path">${(r.path || [r.domain, r.name]).join(' > ')}</div>
                            <div class="search-item-name">${r.name}</div>
                        </div>
                    `).join('');

                    // 绑定点击事件
                    elements.searchDropdown.querySelectorAll('.search-item').forEach(item => {
                        item.addEventListener('click', () => {
                            const nodeId = item.dataset.nodeId;
                            selectNode(nodeId);
                            elements.searchDropdown.classList.remove('show');
                            elements.searchInput.value = '';
                        });
                    });
                }

                elements.searchDropdown.classList.add('show');
            } catch (error) {
                console.error('搜索失败:', error);
            }
        }

        // 选中节点（搜索后）
        function selectNode(nodeId) {
            const node = state.nodes.find(n => n.id === nodeId);
            if (!node) return;

            // 展开父节点
            expandParentNodes(node);

            // 更新图谱
            updateGraph();

            // 等待图谱稳定后聚焦节点
            setTimeout(() => {
                const visibleNode = state.nodes.find(n => n.id === nodeId);
                if (visibleNode) {
                    // 移动视图到节点
                    const transform = d3.zoomIdentity
                        .translate(window.innerWidth / 2 - visibleNode.x * 1.5, window.innerHeight / 2 - visibleNode.y * 1.5)
                        .scale(1.5);

                    state.svg.transition()
                        .duration(750)
                        .call(state.zoom.transform, transform);

                    // 显示题目抽屉
                    showNodeQuestions(visibleNode);
                }
            }, 500);
        }

        // 展开父节点
        function expandParentNodes(node) {
            if (node.level >= 1) {
                const domainNodeId = `domain_${node.domain}`;
                state.expandedNodes.add(domainNodeId);
            }

            if (node.level >= 2) {
                const parentLevel1 = findParentNode(node, 1);
                if (parentLevel1) {
                    state.expandedNodes.add(parentLevel1.id);
                }
            }

            if (node.level >= 3) {
                const parentLevel2 = findParentNode(node, 2);
                if (parentLevel2) {
                    state.expandedNodes.add(parentLevel2.id);
                }
            }
        }

        // 绑定事件
        function bindEvents() {
            // 关闭抽屉
            elements.closeDrawerBtn.addEventListener('click', () => {
                elements.drawer.classList.remove('show');
            });

            // 搜索输入
            let searchTimeout;
            elements.searchInput.addEventListener('input', (e) => {
                clearTimeout(searchTimeout);
                searchTimeout = setTimeout(() => {
                    searchNodes(e.target.value);
                }, 300);
            });

            // 点击外部关闭搜索下拉框
            document.addEventListener('click', (e) => {
                if (!elements.searchInput.contains(e.target) &&
                    !elements.searchDropdown.contains(e.target)) {
                    elements.searchDropdown.classList.remove('show');
                }
            });

            // 筛选按钮
            elements.drawer.addEventListener('click', (e) => {
                if (e.target.classList.contains('filter-btn')) {
                    const status = e.target.dataset.status;
                    state.currentFilter = status;

                    // 更新按钮状态
                    document.querySelectorAll('.filter-btn').forEach(btn => {
                        btn.classList.toggle('active', btn.dataset.status === status);
                    });

                    // 重新加载题目
                    if (state.selectedNodeId) {
                        const node = state.nodes.find(n => n.id === state.selectedNodeId);
                        if (node) {
                            showNodeQuestions(node);
                        }
                    }
                }
            });

            // 关系图例
            elements.legend.addEventListener('click', (e) => {
                const item = e.target.closest('.legend-item');
                if (item) {
                    const relation = item.dataset.relation;
                    state.visibleRelations[relation] = !state.visibleRelations[relation];

                    // 更新UI
                    item.classList.toggle('active', state.visibleRelations[relation]);
                    item.classList.toggle('disabled', !state.visibleRelations[relation]);

                    // 更新图谱
                    updateGraph();
                }
            });

            // 窗口大小变化
            window.addEventListener('resize', () => {
                const width = window.innerWidth;
                const height = window.innerHeight;

                state.svg
                    .attr('width', width)
                    .attr('height', height);

                state.simulation.force('center', d3.forceCenter(width / 2, height / 2));
                state.simulation.alpha(1).restart();
            });

            // 点击空白处关闭抽屉
            document.addEventListener('click', (e) => {
                if (!elements.drawer.contains(e.target) && !e.target.closest('.node')) {
                    // 不关闭抽屉，保持用户体验
                }
            });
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
                <button onclick="location.reload()" style="margin-top: 16px; padding: 8px 16px; border: none; background: #3b82f6; color: white; border-radius: 6px; cursor: pointer;">刷新页面</button>
            `;
            document.body.appendChild(div);
        }

        // 显示加载动画
        function showLoading(message) {
            const existing = document.getElementById('loading-overlay');
            if (existing) {
                existing.querySelector('.loading-message').textContent = message;
                return;
            }

            const div = document.createElement('div');
            div.id = 'loading-overlay';
            div.style.cssText = `
                position: fixed;
                top: 0;
                left: 0;
                width: 100%;
                height: 100%;
                background: rgba(255, 255, 255, 0.9);
                display: flex;
                flex-direction: column;
                justify-content: center;
                align-items: center;
                z-index: 9998;
            `;
            div.innerHTML = `
                <div style="border: 4px solid #f3f4f6; border-top: 4px solid #3b82f6; border-radius: 50%; width: 40px; height: 40px; animation: spin 1s linear infinite;"></div>
                <div class="loading-message" style="margin-top: 16px; color: #64748b; font-size: 14px;">${message}</div>
                <style>
                    @keyframes spin {
                        0% { transform: rotate(0deg); }
                        100% { transform: rotate(360deg); }
                    }
                </style>
            `;
            document.body.appendChild(div);
        }

        // 隐藏加载动画
        function hideLoading() {
            const overlay = document.getElementById('loading-overlay');
            if (overlay) {
                overlay.remove();
            }
        }

        // 启动
        init();
    })();