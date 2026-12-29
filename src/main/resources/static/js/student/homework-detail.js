// student/homework-detail.js
console.log('=== homework-detail.js 已加载 ===');
let homeworkId = null;

document.addEventListener('DOMContentLoaded', function() {
    console.log('=== DOMContentLoaded 触发 ===');
    // 1. 尝试从后端注入的 homeworkData 获取数据
    if (typeof homeworkData !== 'undefined' && homeworkData && homeworkData.id) {
        homeworkId = homeworkData.id;
        console.log('=== 使用 homeworkData ===', homeworkData);
        renderHomework(homeworkData);
    } else {
        // 2. 备用方案：从 URL 路径中提取作业 ID（例如 /student/homework/detail/10）
        const match = window.location.pathname.match(/\/detail\/(\d+)/);
        if (match && match[1]) {
            homeworkId = parseInt(match[1]);
            console.warn('使用 URL 中的 homeworkId:', homeworkId);
            // 如果没有 homeworkData，需要额外请求后端获取数据
            fetchHomeworkDetail(homeworkId);
        } else {
            showMessage('无法获取作业数据，请刷新页面重试', 'error');
            return;
        }
    }

    const submitBtn = document.getElementById('submitHomework');
    if (submitBtn) submitBtn.addEventListener('click', submitHomework);
});

// 如果 homeworkData 不存在，通过 AJAX 加载作业详情
function fetchHomeworkDetail(id) {
    fetch(`/student/homework/detail/${id}`)
        .then(res => res.json())
        .then(data => {
            if (data && data.id) {
                homeworkId = data.id;
                renderHomework(data);
            } else {
                showMessage('加载作业失败，请刷新页面', 'error');
            }
        })
        .catch(err => {
            console.error(err);
            showMessage('网络错误，无法加载作业', 'error');
        });
}

// 渲染作业信息及题目列表
function renderHomework(homework) {
    console.log('=== 作业详情数据 ===', homework);
    console.log('=== 学生答案 ===', homework.myAnswers);
    console.log('=== 是否已提交 ===', homework.submitted);
    console.log('=== 是否已批阅 ===', homework.graded);
    document.getElementById('homework-title').innerText = homework.title || '无标题';
    document.getElementById('deadline').innerText = formatDateTime(homework.deadline) || '无';
    const statusSpan = document.getElementById('status');
    statusSpan.innerText = homework.status || '未知';
    statusSpan.className = `status status-${homework.status}`;

    const container = document.getElementById('questions-container');
    if (!container) return;

    if (!homework.questions || homework.questions.length === 0) {
        container.innerHTML = '<div class="empty-tip">暂无题目</div>';
        return;
    }

    // 生成题目 HTML
    let html = '';
    homework.questions.forEach((item, idx) => {
        const q = item.question;
        if (!q || !q.id) return;
        const order = item.orderIndex || idx + 1;
        console.log('=== 生成问题 ===');
        console.log('question:', q);
        console.log('question id:', q.id, 'type:', q.type);

        html += `<div class="question-item" data-question-id="${q.id}" data-type="${q.type}">
                    <div class="question-header">
                        <span class="q-index">${order}.</span>
                        <span class="q-content">${escapeHtml(q.content)}</span>
                    </div>`;

        switch (q.type) {
            case 'SINGLE':
                html += `<div class="options">`;
                (q.optionContents || []).forEach((opt, index) => {
                    const optionLetter = String.fromCharCode(65 + index); // A, B, C, ...
                    html += `<label><input type="radio" name="q_${q.id}" value="${optionLetter}"> <span>${escapeHtml(opt)}</span></label>`;
                });
                html += `</div>`;
                break;
            case 'MULTI':
                html += `<div class="options">`;
                (q.optionContents || []).forEach((opt, index) => {
                    const optionLetter = String.fromCharCode(65 + index); // A, B, C, ...
                    html += `<label><input type="checkbox" name="q_${q.id}" value="${optionLetter}"> <span>${escapeHtml(opt)}</span></label>`;
                });
                html += `</div>`;
                break;
            case 'FILL':
                html += `<div class="fill-answer"><input type="text" name="q_${q.id}" placeholder="填写答案" class="fill-input"></div>`;
                break;
            case 'TRUE_FALSE':
                html += `<div class="tf-answer"><select name="q_${q.id}"><option value="true">正确</option><option value="false">错误</option></select></div>`;
                break;
            case 'SUBJECTIVE':
                html += `<div class="subjective-answer"><textarea name="q_${q.id}" rows="4" placeholder="输入主观题答案"></textarea></div>`;
                break;
            default:
                html += `<div>未知题型</div>`;
        }
        html += `</div>`;
    });
    container.innerHTML = html;

    // ========== 填充已提交的答案 ==========
    console.log('=== 开始填充答案 ===');
    console.log('submitted:', homework.submitted);
    console.log('myAnswers:', homework.myAnswers);
    console.log('myAnswers.length:', homework.myAnswers ? homework.myAnswers.length : 0);
    
    // 正确题数计数器
    let correctCount = 0;
    
    if (homework.submitted && homework.myAnswers && homework.myAnswers.length > 0) {
        homework.myAnswers.forEach(ans => {
            console.log('=== 处理答案 ===');
            console.log('answer:', ans);
            const qid = ans.questionId;
            const answer = ans.answer;
            console.log('qid:', qid, 'answer:', answer);
            const questionDiv = document.querySelector(`.question-item[data-question-id="${qid}"]`);
            console.log('questionDiv found:', !!questionDiv);
            
            // 调试：查看所有 question-item 元素
            const allQuestionItems = document.querySelectorAll('.question-item');
            console.log('所有 question-item 元素数量:', allQuestionItems.length);
            allQuestionItems.forEach((item, index) => {
                const itemId = item.getAttribute('data-question-id');
                console.log('question-item', index, 'data-question-id:', itemId);
            });
            if (!questionDiv) return;
            const type = questionDiv.getAttribute('data-type');

            if (type === 'SINGLE') {
                // 先尝试按选项字母匹配
                let radio = questionDiv.querySelector(`input[name="q_${qid}"][value="${answer}"]`);
                if (radio) {
                    radio.checked = true;
                } else {
                    // 如果找不到，尝试在选项文本中查找匹配的项
                    const options = questionDiv.querySelectorAll('.options label');
                    console.log('选项数量:', options.length);
                    options.forEach((label, index) => {
                        const text = label.querySelector('span').innerText;
                        console.log('选项', index, '文本:', text, '是否匹配:', text === answer || text.includes(answer));
                        if (text === answer || text.includes(answer)) {
                            const optionLetter = String.fromCharCode(65 + index);
                            console.log('找到匹配的选项，字母:', optionLetter);
                            radio = questionDiv.querySelector(`input[name="q_${qid}"][value="${optionLetter}"]`);
                            console.log('找到radio:', !!radio);
                            if (radio) {
                                radio.checked = true;
                                console.log('设置radio为选中');
                            }
                        }
                    });
                }
            } else if (type === 'MULTI') {
                const selectedValues = answer.split(',');
                selectedValues.forEach(val => {
                    // 先尝试按选项字母匹配
                    let checkbox = questionDiv.querySelector(`input[name="q_${qid}"][value="${val}"]`);
                    if (checkbox) {
                        checkbox.checked = true;
                    } else {
                        // 如果找不到，尝试在选项文本中查找匹配的项
                        const options = questionDiv.querySelectorAll('.options label');
                        options.forEach((label, index) => {
                            const text = label.querySelector('span').innerText;
                            if (text === val || text.includes(val)) {
                                const optionLetter = String.fromCharCode(65 + index);
                                checkbox = questionDiv.querySelector(`input[name="q_${qid}"][value="${optionLetter}"]`);
                                if (checkbox) checkbox.checked = true;
                            }
                        });
                    }
                });
            } else if (type === 'FILL') {
                const input = questionDiv.querySelector(`input[name="q_${qid}"]`);
                if (input) input.value = answer;
            } else if (type === 'TRUE_FALSE') {
                const select = questionDiv.querySelector(`select[name="q_${qid}"]`);
                if (select) select.value = answer;
            } else if (type === 'SUBJECTIVE') {
                const textarea = questionDiv.querySelector(`textarea[name="q_${qid}"]`);
                if (textarea) textarea.value = answer;
            }

            // 如果作业已批阅，显示正确答案和批阅状态
            if (homework.graded === true) {
                const question = homework.questions.find(q => q.question.id === qid);
                if (question && question.question.correctAnswer) {
                    let correctAnswerText = question.question.correctAnswer;
                    let isCorrect = false;
                    
                    // 比较学生答案和正确答案
                    if (type === 'SINGLE') {
                        // 学生答案是选项文本，需要转换为字母比较
                        const studentAnswerLetter = question.question.optionContents.findIndex(opt => 
                            opt === answer || (answer && answer.includes(opt))
                        );
                        const correctLetter = correctAnswerText.trim();
                        isCorrect = studentAnswerLetter !== -1 && 
                                   String.fromCharCode(65 + studentAnswerLetter) === correctLetter;
                    } else if (type === 'MULTI') {
                        // 多选题比较
                        const studentAnswers = answer.split(',').map(a => a.trim());
                        const correctAnswers = correctAnswerText.split(',').map(a => a.trim());
                        isCorrect = studentAnswers.length === correctAnswers.length &&
                                   studentAnswers.every(a => correctAnswers.includes(a));
                    } else if (type === 'FILL' || type === 'SUBJECTIVE') {
                        // 填空题和主观题严格比较
                        isCorrect = answer.trim() === correctAnswerText.trim();
                    } else if (type === 'TRUE_FALSE') {
                        isCorrect = answer === correctAnswerText;
                    }
                    
                    // 格式化正确答案显示
                    if (type === 'TRUE_FALSE') {
                        correctAnswerText = correctAnswerText === 'true' ? '正确' : '错误';
                    } else if ((type === 'SINGLE' || type === 'MULTI') && question.question.optionContents) {
                        const answerLabels = correctAnswerText.split(',').map(label => label.trim());
                        const answerTexts = answerLabels.map(label => {
                            const index = label.charCodeAt(0) - 65; // A->0, B->1, ...
                            if (index >= 0 && index < question.question.optionContents.length) {
                                return `${label}. ${question.question.optionContents[index]}`;
                            }
                            return label;
                        });
                        correctAnswerText = answerTexts.join(', ');
                    }

                    // 添加正确/错误标记和正确答案显示
                    const correctAnswerDiv = document.createElement('div');
                    correctAnswerDiv.className = `correct-answer ${isCorrect ? 'correct' : 'incorrect'}`;
                    const markIcon = isCorrect ? '✓' : '✗';
                    const markText = isCorrect ? '正确' : '错误';
                    correctAnswerDiv.innerHTML = `<span class="mark-icon">${markIcon}</span><span class="mark-text">${markText}</span><span class="answer-label">正确答案：</span>${escapeHtml(correctAnswerText)}`;
                    questionDiv.appendChild(correctAnswerDiv);
                    
                    // 增加正确题数计数
                    if (isCorrect) {
                        correctCount++;
                    }
                }
            }
        });
    }

    // 处理已提交状态
    if (homework.submitted) {
        document.querySelectorAll('.options input, .fill-input, select, textarea').forEach(el => el.disabled = true);
        const submitBtn = document.getElementById('submitHomework');
        if (submitBtn) submitBtn.style.display = 'none';

        let infoHtml = `<div class="submission-info" style="background:#f6f8fa; padding:12px; border-radius:8px; margin-bottom:20px; border-left:4px solid #1677ff;">`;
        if (homework.graded === true) {
            infoHtml += `<p><strong>批阅状态：</strong>已批阅`;
            // 显示正确题数
            const totalQuestions = homework.questions ? homework.questions.length : 0;
            infoHtml += `　<span style="color:#52c41a;">正确 ${correctCount}/${totalQuestions} 题</span>`;
            infoHtml += `</p>`;
        } else if (homework.graded === false) {
            infoHtml += `<p><strong>批阅状态：</strong>等待批阅</p>`;
        } else {
            infoHtml += `<p><strong>状态：</strong>已提交，等待批阅</p>`;
        }
        infoHtml += `</div>`;
        container.insertAdjacentHTML('beforebegin', infoHtml);
    }
}

// 收集所有答案
function collectAnswers() {
    const answers = [];
    const items = document.querySelectorAll('.question-item');
    items.forEach(item => {
        const qid = item.getAttribute('data-question-id');
        if (!qid) {
            console.warn('题目缺少 data-question-id 属性，跳过');
            return;
        }
        const type = item.getAttribute('data-type');
        let answer = null;

        if (type === 'SINGLE') {
            const selected = item.querySelector(`input[name="q_${qid}"]:checked`);
            answer = selected ? selected.value : null;
        } else if (type === 'MULTI') {
            const checked = Array.from(item.querySelectorAll(`input[name="q_${qid}"]:checked`)).map(cb => cb.value);
            answer = checked.length ? checked.join(',') : null;
        } else if (type === 'FILL') {
            const input = item.querySelector(`input[name="q_${qid}"]`);
            answer = input ? input.value.trim() : '';
        } else if (type === 'TRUE_FALSE') {
            const select = item.querySelector(`select[name="q_${qid}"]`);
            answer = select ? select.value : null;
        } else if (type === 'SUBJECTIVE') {
            const textarea = item.querySelector(`textarea[name="q_${qid}"]`);
            answer = textarea ? textarea.value.trim() : '';
        }

        if (answer && answer !== '') {
            answers.push({ questionId: parseInt(qid), answer: answer });
        }
    });
    return answers;
}

// 验证所有题目是否都已作答
function validateForm() {
    let isValid = true;
    const items = document.querySelectorAll('.question-item');
    items.forEach(item => {
        const qid = item.getAttribute('data-question-id');
        if (!qid) return;
        const type = item.getAttribute('data-type');
        let hasAnswer = false;

        if (type === 'SINGLE') {
            hasAnswer = item.querySelector(`input[name="q_${qid}"]:checked`) !== null;
        } else if (type === 'MULTI') {
            hasAnswer = item.querySelectorAll(`input[name="q_${qid}"]:checked`).length > 0;
        } else if (type === 'FILL') {
            const input = item.querySelector(`input[name="q_${qid}"]`);
            hasAnswer = input && input.value.trim() !== '';
        } else if (type === 'TRUE_FALSE') {
            const select = item.querySelector(`select[name="q_${qid}"]`);
            hasAnswer = select && select.value !== '';
        } else if (type === 'SUBJECTIVE') {
            const textarea = item.querySelector(`textarea[name="q_${qid}"]`);
            hasAnswer = textarea && textarea.value.trim() !== '';
        }

        if (!hasAnswer) {
            item.style.borderLeft = '4px solid #f56c6c';
            isValid = false;
        } else {
            item.style.borderLeft = '4px solid #67c23a';
        }
    });
    return isValid;
}

// 提交作业
function submitHomework() {
    // 检查 homeworkId 是否有效
    if (!homeworkId) {
        showMessage('作业ID无效，请刷新页面重试', 'error');
        return;
    }

    if (!validateForm()) {
        showMessage('请完成所有题目后再提交', 'error');
        return;
    }
    if (!confirm('确定要提交作业吗？提交后无法修改。')) return;

    const answers = collectAnswers();
    if (answers.length === 0) {
        showMessage('没有可提交的答案', 'error');
        return;
    }

    const submitData = {
        homeworkId: homeworkId,
        answers: answers
    };
    console.log('提交数据:', submitData);

    fetch('/student/homework/submit', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(submitData)
    })
    .then(res => res.json())
    .then(data => {
        if (data.success) {
            showMessage('提交成功！', 'success');
            setTimeout(() => {
                window.location.href = '/student/index?tab=homework';
            }, 1500);
        } else {
            showMessage(data.message || '提交失败', 'error');
        }
    })
    .catch(err => {
        console.error(err);
        showMessage('网络错误，请重试', 'error');
    });
}

// 显示提示消息
function showMessage(message, type) {
    const existing = document.querySelector('.message-toast');
    if (existing) existing.remove();
    const div = document.createElement('div');
    div.className = `message-toast ${type}`;
    div.innerHTML = `<span>${escapeHtml(message)}</span><button onclick="this.parentElement.remove()">×</button>`;
    div.style.cssText = `
        position: fixed; top: 20px; right: 20px; padding: 12px 20px;
        border-radius: 4px; color: white; font-weight: bold; z-index: 1000;
        box-shadow: 0 4px 12px rgba(0,0,0,0.3); display: flex;
        align-items: center; justify-content: space-between; min-width: 300px;
        background-color: ${type === 'success' ? '#67c23a' : (type === 'error' ? '#f56c6c' : '#409eff')};
    `;
    document.body.appendChild(div);
    setTimeout(() => div.remove(), 3000);
}

// 防XSS
function escapeHtml(str) {
    if (!str) return '';
    return str.replace(/[&<>]/g, function(m) {
        if (m === '&') return '&amp;';
        if (m === '<') return '&lt;';
        if (m === '>') return '&gt;';
        return m;
    });
}

// 格式化日期时间
function formatDateTime(dateTimeStr) {
    if (!dateTimeStr) return '';
    try {
        const date = new Date(dateTimeStr);
        return date.toLocaleString('zh-CN', {
            year: 'numeric',
            month: '2-digit',
            day: '2-digit',
            hour: '2-digit',
            minute: '2-digit'
        });
    } catch (e) {
        return dateTimeStr;
    }
}