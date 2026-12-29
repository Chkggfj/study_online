// 作业创建页面 JS
let typeInput = document.getElementById('type');
let questionListDiv = document.getElementById('questionList');
let questions = [];
let editingHomeworkId = null;  // 编辑模式下的作业ID

// 获取URL参数，判断是否为编辑模式
const urlParams = new URLSearchParams(window.location.search);
const homeworkIdParam = urlParams.get('homeworkId');
if (homeworkIdParam) {
    editingHomeworkId = parseInt(homeworkIdParam, 10);
    loadHomeworkForEdit(editingHomeworkId);
}

// 加载待编辑的作业数据
function loadHomeworkForEdit(homeworkId) {
    fetch(`/teacher/course/homework/detail/${homeworkId}`)
        .then(res => res.json())
        .then(data => {
            // 填充标题和描述
            document.getElementById('homeworkTitle').value = data.title || '';
            document.getElementById('homeworkDesc').value = data.description || '';
            // 转换题目数据
            if (data.questions && data.questions.length > 0) {
                questions = data.questions.map(item => {
                    const q = item.question;
                    return {
                        type: q.type,
                        content: q.content,
                        optionContents: q.optionContents || [],
                        correctAnswer: q.correctAnswer,
                        creatorId: Number(document.getElementById('teacherId').value),
                        source: 'homework'
                        // 注意：没有 score 字段
                    };
                });
                renderQuestionList();
            }
        })
        .catch(err => {
            console.error(err);
            alert('加载作业数据失败，请刷新重试');
        });
}

// 题型切换（保持不变）
document.querySelectorAll('.type-btn').forEach(btn => {
    btn.addEventListener('click', () => {
        document.querySelectorAll('.type-btn').forEach(b => b.classList.remove('active'));
        btn.classList.add('active');
        let type = btn.dataset.type;
        typeInput.value = type;
        const isChoice = (type === 'SINGLE' || type === 'MULTI');
        document.getElementById('optionBox').style.display = isChoice ? 'block' : 'none';
        document.getElementById('singleAnswer').style.display = (type === 'SINGLE') ? 'block' : 'none';
        document.getElementById('multiAnswer').style.display = (type === 'MULTI') ? 'block' : 'none';
        document.getElementById('fillBox').style.display = (type === 'FILL') ? 'block' : 'none';
        document.getElementById('tfBox').style.display = (type === 'TRUE_FALSE') ? 'block' : 'none';
        // 清空表单
        document.getElementById('content').value = '';
        document.querySelectorAll('.opt-input').forEach(inp => inp.value = '');
        document.getElementById('singleSelect').selectedIndex = 0;
        document.querySelectorAll('#multiAnswer input[type="checkbox"]').forEach(cb => cb.checked = false);
        document.getElementById('fillAnswer').value = '';
        document.getElementById('tfAnswer').selectedIndex = 0;
    });
});

// 添加题目（无分数）
function addQuestion() {
    let type = typeInput.value;
    let content = document.getElementById('content').value.trim();
    if (!content) {
        alert("请输入题干");
        return;
    }
    let options = [];
    let correctAnswer = '';

    if (type === 'SINGLE' || type === 'MULTI') {
        const optInputs = document.querySelectorAll('.opt-input');
        options = Array.from(optInputs).map(inp => inp.value.trim());
        if (options.some(opt => opt === '')) {
            alert('请填写所有选项');
            return;
        }
    }
    if (type === 'SINGLE') {
        correctAnswer = document.getElementById('singleSelect').value;
        if (!correctAnswer) {
            alert('请选择正确答案');
            return;
        }
    } else if (type === 'MULTI') {
        const checked = Array.from(document.querySelectorAll('#multiAnswer input[type="checkbox"]:checked'))
                        .map(cb => cb.value);
        if (checked.length === 0) {
            alert('请至少选择一个正确答案');
            return;
        }
        correctAnswer = checked.join(',');
    } else if (type === 'FILL') {
        correctAnswer = document.getElementById('fillAnswer').value.trim();
        if (!correctAnswer) {
            alert('请输入答案');
            return;
        }
    } else if (type === 'TRUE_FALSE') {
        correctAnswer = document.getElementById('tfAnswer').value;
        if (!correctAnswer) {
            alert('请选择答案');
            return;
        }
    } else if (type === 'SUBJECTIVE') {
        correctAnswer = '';
    }

    const questionData = {
        type: type,
        content: content,
        optionContents: options,
        correctAnswer: correctAnswer,
        creatorId: Number(document.getElementById('teacherId').value),
        source: 'homework'
    };

    // 检查是否在编辑模式
    if (window.editingQuestionIndex !== undefined && window.editingQuestionIndex !== null) {
        // 更新现有题目
        questions[window.editingQuestionIndex] = questionData;
        window.editingQuestionIndex = null;
        document.getElementById('addQuestionBtn').innerText = '+ 添加题目';
    } else {
        // 添加新题目
        questions.push(questionData);
    }

    renderQuestionList();  // 刷新左侧列表

    // 清空表单
    document.getElementById('content').value = '';
    document.querySelectorAll('.opt-input').forEach(inp => inp.value = '');
    document.getElementById('singleSelect').selectedIndex = 0;
    document.querySelectorAll('#multiAnswer input[type="checkbox"]').forEach(cb => cb.checked = false);
    document.getElementById('fillAnswer').value = '';
    document.getElementById('tfAnswer').selectedIndex = 0;
}

function getTypeName(type) {
    const map = {
        'SINGLE': '单选',
        'MULTI': '多选',
        'FILL': '填空',
        'TRUE_FALSE': '判断',
        'SUBJECTIVE': '主观'
    };
    return map[type] || type;
}

function renderQuestionList() {
    const container = document.getElementById('questionList');
    if (!container) return;
    if (questions.length === 0) {
        container.innerHTML = '';
        return;
    }

    let html = '';
    questions.forEach((q, idx) => {
        let preview = q.content.length > 30 ? q.content.substring(0, 30) + '...' : q.content;
        let typeName = getTypeName(q.type);
        let tag = q.dbQuestionId ? '<small style="color:#1677ff">已入库</small>' : '<small style="color:#999">新建</small>';
        html += `
            <div class="question-item" data-index="${idx}" style="cursor: pointer;">
                <div class="question-preview">
                    <strong>[${typeName}]</strong> ${preview}
                    <div>${tag}</div>
                </div>
                <button type="button" class="delete-question-btn" data-index="${idx}" style="background: #ff4d4f; color: white; border: none; border-radius: 4px; padding: 4px 8px; cursor: pointer; font-size: 12px; margin-top: 5px;">删除</button>
            </div>
        `;
    });
    container.innerHTML = html;

    document.querySelectorAll('.question-item').forEach(item => {
        item.addEventListener('click', () => {
            const idx = parseInt(item.getAttribute('data-index'), 10);
            if (!isNaN(idx)) {
                editQuestion(idx);
            }
        });
    });

    document.querySelectorAll('.delete-question-btn').forEach(btn => {
        btn.addEventListener('click', (e) => {
            e.stopPropagation();
            const idx = parseInt(btn.getAttribute('data-index'), 10);
            if (!isNaN(idx)) {
                questions.splice(idx, 1);
                renderQuestionList();
            }
        });
    });
}

// 编辑题目：将题目数据回填到右侧表单
function editQuestion(index) {
    const question = questions[index];
    if (!question) return;

    // 设置题型并切换到对应表单
    typeInput.value = question.type;
    document.querySelectorAll('.type-btn').forEach(btn => {
        btn.classList.toggle('active', btn.dataset.type === question.type);
    });

    // 切换表单显示
    const isChoice = (question.type === 'SINGLE' || question.type === 'MULTI');
    document.getElementById('optionBox').style.display = isChoice ? 'block' : 'none';
    document.getElementById('singleAnswer').style.display = (question.type === 'SINGLE') ? 'block' : 'none';
    document.getElementById('multiAnswer').style.display = (question.type === 'MULTI') ? 'block' : 'none';
    document.getElementById('fillBox').style.display = (question.type === 'FILL') ? 'block' : 'none';
    document.getElementById('tfBox').style.display = (question.type === 'TRUE_FALSE') ? 'block' : 'none';

    // 回填题干
    document.getElementById('content').value = question.content;

    // 回填选项（选择题）
    if (isChoice && question.optionContents) {
        const optInputs = document.querySelectorAll('.opt-input');
        optInputs.forEach((input, i) => {
            input.value = question.optionContents[i] || '';
        });
    }

    // 回填答案
    if (question.type === 'SINGLE') {
        document.getElementById('singleSelect').value = question.correctAnswer || 'A';
    } else if (question.type === 'MULTI') {
        // 清空所有复选框
        document.querySelectorAll('#multiAnswer input[type="checkbox"]').forEach(cb => cb.checked = false);
        // 根据正确答案勾选
        if (question.correctAnswer) {
            const answers = question.correctAnswer.split(',');
            answers.forEach(ans => {
                const checkbox = document.querySelector(`#multiAnswer input[value="${ans}"]`);
                if (checkbox) checkbox.checked = true;
            });
        }
    } else if (question.type === 'FILL') {
        document.getElementById('fillAnswer').value = question.correctAnswer || '';
    } else if (question.type === 'TRUE_FALSE') {
        document.getElementById('tfAnswer').value = question.correctAnswer || 'true';
    }

    // 存储当前编辑的题目索引，用于后续更新
    window.editingQuestionIndex = index;

    // 改变添加按钮文本为"更新题目"
    document.getElementById('addQuestionBtn').innerText = '更新题目';
}

// 保存作业（创建或更新）
function saveHomework() {
    if (questions.length === 0) {
        alert("请先添加题目");
        return;
    }
    const title = document.getElementById("homeworkTitle").value.trim();
    if (!title) {
        alert("请填写作业标题");
        return;
    }
    const description = document.getElementById("homeworkDesc").value.trim();
    const teacherId = Number(document.getElementById("teacherId").value);
    const courseId = Number(document.getElementById("courseId").value);

    // 构建题目DTO（用于批量保存）
    const questionDtos = questions.map(q => ({
        content: q.content,
        type: q.type,
        optionContents: q.optionContents,
        correctAnswer: q.correctAnswer,
        creatorId: q.creatorId,
        source: q.source
    }));

    if (editingHomeworkId !== null) {
        // 更新模式：先批量保存题目，再更新作业
        fetch('/teacher/question/batch-save', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(questionDtos)
        })
        .then(res => {
            if (!res.ok) throw new Error('题目保存失败');
            return res.json();
        })
        .then(data => {
            const savedIds = data.savedIds;
            if (!Array.isArray(savedIds) || savedIds.length !== questions.length) {
                throw new Error('题目保存结果异常');
            }
            const homeworkDto = {
                homeworkId: editingHomeworkId,
                title: title,
                description: description,
                teacherId: teacherId,
                courseId: courseId,
                questions: savedIds.map((qid, idx) => ({
                    question: { id: qid },
                    orderIndex: idx + 1
                }))
            };
            return fetch('/teacher/course/homework/update', {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(homeworkDto)
            });
        })
        .then(res => {
            if (!res.ok) throw new Error('作业更新失败');
            return res.json();
        })
        .then(() => {
            alert("作业更新成功！");
            window.location.href = `/teacher/course/detail/${courseId}?type=homework`;
        })
        .catch(err => {
            console.error(err);
            alert("更新失败：" + err.message);
        });
    } else {
        // 创建模式：先批量保存题目，再创建作业
        fetch('/teacher/question/batch-save', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(questionDtos)
        })
        .then(res => {
            if (!res.ok) throw new Error('题目保存失败');
            return res.json();
        })
        .then(data => {
            const savedIds = data.savedIds;
            if (!Array.isArray(savedIds) || savedIds.length !== questions.length) {
                throw new Error('题目保存结果异常');
            }
            const homeworkDto = {
                title: title,
                description: description,
                teacherId: teacherId,
                courseId: courseId,
                questions: savedIds.map((qid, idx) => ({
                    question: { id: qid },
                    orderIndex: idx + 1
                }))
            };
            return fetch('/teacher/course/homework/create', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(homeworkDto)
            });
        })
        .then(res => {
            if (!res.ok) throw new Error('作业创建失败');
            return res.json();
        })
        .then(data => {
            const homeworkId = data.homeworkId || data.id;
            if (!homeworkId) throw new Error('未返回作业ID');
            alert("作业保存成功！");
            window.location.href = `/teacher/course/detail/${courseId}?type=homework`;
        })
        .catch(err => {
            console.error(err);
            alert("保存失败：" + err.message);
        });
    }
}

// 绑定事件
document.getElementById('addQuestionBtn').addEventListener('click', addQuestion);
document.getElementById('saveHomeworkBtn').addEventListener('click', saveHomework);