// student/exam-detail.js
let examId = null;
let examTitle = '';
let examStartTime = '';
let examEndTime = '';
let countdownInterval = null;
let countdownSubmitTimeout = null;
let visibilityHandler = null;
let isAutoSubmitting = false;

document.addEventListener('DOMContentLoaded', function() {
    console.log('exam-detail.js 已加载');
    console.log('initialExamId:', initialExamId);
    console.log('initialExamTitle:', initialExamTitle);
    console.log('initialExamStartTime:', initialExamStartTime);
    console.log('initialExamEndTime:', initialExamEndTime);
    
    if (typeof initialExamId !== 'undefined' && initialExamId && initialExamId > 0) {
        examId = parseInt(initialExamId, 10);
    } else {
        const match = window.location.pathname.match(/\/view\/(\d+)/);
        if (match && match[1]) {
            examId = parseInt(match[1], 10);
        }
    }

    console.log('解析后的 examId:', examId);

    if (typeof initialExamTitle !== 'undefined' && initialExamTitle) {
        examTitle = initialExamTitle;
    }
    if (typeof initialExamStartTime !== 'undefined' && initialExamStartTime) {
        examStartTime = initialExamStartTime;
    }
    if (typeof initialExamEndTime !== 'undefined' && initialExamEndTime) {
        examEndTime = initialExamEndTime;
    }

    if (!examId) {
        showMessage('无法获取考试ID，请刷新页面重试', 'error');
        renderError('考试数据加载失败');
        return;
    }

    renderExamHeader();
    console.log('准备调用 fetchExamDetail');
    fetchExamDetail(examId);

    const submitBtn = document.getElementById('submitExam');
    if (submitBtn) submitBtn.addEventListener('click', submitExam);
});

function renderExamHeader() {
    if (typeof examTitle !== 'undefined' && examTitle) {
        document.getElementById('exam-title').innerText = examTitle;
    }
    if (typeof examStartTime !== 'undefined' && typeof examEndTime !== 'undefined') {
        const metaTime = document.querySelector('.meta span');
        if (metaTime) {
            metaTime.innerHTML = `考试时间：<span>${formatDateTime(examStartTime)} ~ ${formatDateTime(examEndTime)}</span>`;
        }
    }
}

function fetchExamDetail(id) {
    console.log('开始获取考试详情，id:', id);
    fetch(`/student/exam/detail/${id}`)
        .then(res => {
            console.log('fetch 响应状态:', res.status);
            return res.json().then(data => ({ ok: res.ok, data }));
        })
        .then(({ ok, data }) => {
            console.log('fetch 响应数据:', data);
            if (!ok || data == null || data.error) {
                const message = data && (data.message || data.error) ? (data.message || data.error) : '加载考试失败';
                showMessage(message, 'error');
                renderError(message);
                return;
            }
            console.log('准备调用 renderExamDetail');
            renderExamDetail(data);
        })
        .catch(err => {
            console.error('fetch 错误:', err);
            showMessage('网络错误，无法加载考试', 'error');
            renderError('网络错误，无法加载考试');
        });
}

function renderExamDetail(exam) {
    if (!exam) {
        renderError('考试数据不可用');
        return;
    }

    document.getElementById('exam-title').innerText = exam.title || examTitle || '考试详情';
    const statusInfo = computeExamStatus(exam.startTime, exam.endTime);
    const statusSpan = document.getElementById('status');
    statusSpan.innerText = statusInfo.display;
    statusSpan.className = `status ${statusInfo.className}`;

    if (statusInfo.key === 'not_started') {
        renderError('考试未开始，请耐心等待');
        hideSubmitButton();
        return;
    }

    const container = document.getElementById('questions-container');
    if (!exam.questions || exam.questions.length === 0) {
        container.innerHTML = '<div class="empty-tip">暂无题目</div>';
    } else {
        container.innerHTML = exam.questions.map((item, index) => renderQuestionItem(item, index + 1, statusInfo.key !== 'in_progress' || exam.submitted)).join('');
    }

    console.log('检查 myAnswers:', exam.myAnswers);
    console.log('myAnswers 长度:', exam.myAnswers ? exam.myAnswers.length : 'null 或 undefined');
    console.log('exam.submitted:', exam.submitted);
    
    if (exam.submitted && exam.myAnswers && exam.myAnswers.length > 0) {
        console.log('调用 fillSubmittedAnswers');
        fillSubmittedAnswers(exam.myAnswers, exam);
    } else {
        console.log('不调用 fillSubmittedAnswers 的原因：');
        console.log('- exam.submitted:', exam.submitted);
        console.log('- exam.myAnswers:', exam.myAnswers);
        console.log('- exam.myAnswers.length:', exam.myAnswers ? exam.myAnswers.length : 'N/A');
    }

    console.log('考试状态：', statusInfo);
    console.log('是否已提交：', exam.submitted);
    
    if (statusInfo.key !== 'in_progress' || exam.submitted) {
        if (statusInfo.key === 'ended' && !exam.submitted) {
            showMessage('考试已结束，当前为查看模式', 'info');
        }
        disableAnswerInputs();
        hideSubmitButton();
    } else if (statusInfo.key === 'in_progress' && !exam.submitted) {
        console.log('调用 startCountdown，考试结束时间：', exam.endTime);
        startCountdown(exam.endTime);
        window.addEventListener('beforeunload', function(e) {
            const message = '考试正在进行中，确定要离开吗？离开将导致未提交的答案丢失！';
            e.preventDefault();
            e.returnValue = message;
            return message;
        });
    }

    if (exam.submitted) {
        renderSubmissionInfo(exam);
    }
}

function renderQuestionItem(item, order, readOnly) {
    const q = item.question;
    const score = item.score || 0;
    const content = escapeHtml(q.content || '');
    const type = q.type || '';
    const questionClasses = ['question-item'];
    if (readOnly) questionClasses.push('readonly');

    let html = `
        <div class="${questionClasses.join(' ')}" data-question-id="${q.id}" data-type="${type}">
            <div class="question-header">
                <span class="q-index">${order}.</span>
                <span class="q-content">${content}</span>
                ${score > 0 ? `<span class="q-score">（${score}分）</span>` : ''}
            </div>
    `;

    const disabled = readOnly ? 'disabled' : '';
    switch (type) {
        case 'SINGLE':
            html += '<div class="options">';
            (q.optionContents || []).forEach((opt, index) => {
                const escaped = escapeHtml(opt);
                const optionLetter = String.fromCharCode(65 + index); // A, B, C, ...
                html += `<label><input type="radio" name="q_${q.id}" value="${optionLetter}" ${disabled}> <span>${escaped}</span></label>`;
            });
            html += '</div>';
            break;
        case 'MULTI':
            html += '<div class="options">';
            (q.optionContents || []).forEach((opt, index) => {
                const escaped = escapeHtml(opt);
                const optionLetter = String.fromCharCode(65 + index); // A, B, C, ...
                html += `<label><input type="checkbox" name="q_${q.id}" value="${optionLetter}" ${disabled}> <span>${escaped}</span></label>`;
            });
            html += '</div>';
            break;
        case 'FILL':
            html += `<div class="fill-answer"><input type="text" name="q_${q.id}" placeholder="填写答案" class="fill-input" ${disabled}></div>`;
            break;
        case 'TRUE_FALSE':
            html += `
                <div class="tf-answer">
                    <select name="q_${q.id}" ${disabled}>
                        <option value="">请选择</option>
                        <option value="true">正确</option>
                        <option value="false">错误</option>
                    </select>
                </div>
            `;
            break;
        case 'SUBJECTIVE':
            html += `<div class="subjective-answer"><textarea name="q_${q.id}" rows="4" placeholder="输入主观题答案" ${disabled}></textarea></div>`;
            break;
        default:
            html += '<div>未知题型</div>';
    }

    html += '</div>';
    return html;
}

function fillSubmittedAnswers(answers, exam) {
    console.log('=== 开始填充考试答案 ===');
    console.log('answers:', answers);
    console.log('answers.length:', answers.length);
    
    // 打印所有 question-item 元素
    const questionItems = document.querySelectorAll('.question-item');
    console.log('所有 question-item 元素数量:', questionItems.length);
    questionItems.forEach(item => {
        console.log('question-item:', item.getAttribute('data-question-id'), item.getAttribute('data-type'));
    });
    
    answers.forEach(ans => {
        console.log('处理答案:', ans);
        const qid = ans.questionId;
        const value = ans.answer || '';
        console.log('qid:', qid, 'value:', value);
        const questionDiv = document.querySelector(`.question-item[data-question-id="${qid}"]`);
        console.log('questionDiv found:', !!questionDiv);
        if (!questionDiv) return;
        const type = questionDiv.getAttribute('data-type');
        console.log('type:', type);

        if (type === 'SINGLE') {
            console.log('处理单选题，value:', value);
            // 查找所有单选按钮
            const radios = questionDiv.querySelectorAll(`input[name="q_${qid}"]`);
            console.log('单选按钮数量:', radios.length);
            radios.forEach((radio, index) => {
                console.log('单选按钮', index, 'value:', radio.value, 'label:', radio.nextElementSibling.textContent);
            });
            
            // 尝试通过值匹配
            const radio = questionDiv.querySelector(`input[name="q_${qid}"][value="${escapeHtml(value)}"]`);
            console.log('找到radio:', !!radio);
            if (radio) {
                radio.checked = true;
                console.log('设置radio为选中');
            } else {
                // 尝试通过标签文本匹配
                const optionTexts = questionDiv.querySelectorAll('.options label span');
                optionTexts.forEach((span, index) => {
                    if (span.textContent === value || (value && span.textContent.includes(value))) {
                        const correspondingRadio = questionDiv.querySelectorAll(`input[name="q_${qid}"]`)[index];
                        if (correspondingRadio) {
                            correspondingRadio.checked = true;
                            console.log('通过标签文本匹配并设置选中');
                        }
                    }
                });
            }
        } else if (type === 'MULTI') {
            console.log('处理多选题，value:', value);
            const values = value.split(',').map(v => v.trim()).filter(Boolean);
            console.log('多选题答案数组:', values);
            
            // 查找所有复选框
            const checkboxes = questionDiv.querySelectorAll(`input[name="q_${qid}"]`);
            console.log('复选框数量:', checkboxes.length);
            checkboxes.forEach((checkbox, index) => {
                console.log('复选框', index, 'value:', checkbox.value, 'label:', checkbox.nextElementSibling.textContent);
            });
            
            values.forEach(val => {
                console.log('处理多选答案:', val);
                const checkbox = questionDiv.querySelector(`input[name="q_${qid}"][value="${escapeHtml(val)}"]`);
                console.log('找到checkbox:', !!checkbox);
                if (checkbox) {
                    checkbox.checked = true;
                    console.log('设置checkbox为选中');
                } else {
                    // 尝试通过标签文本匹配
                    const optionTexts = questionDiv.querySelectorAll('.options label span');
                    optionTexts.forEach((span, index) => {
                        if (span.textContent === val || (val && span.textContent.includes(val))) {
                            const correspondingCheckbox = questionDiv.querySelectorAll(`input[name="q_${qid}"]`)[index];
                            if (correspondingCheckbox) {
                                correspondingCheckbox.checked = true;
                                console.log('通过标签文本匹配并设置选中');
                            }
                        }
                    });
                }
            });
        } else if (type === 'FILL') {
            const input = questionDiv.querySelector(`input[name="q_${qid}"]`);
            if (input) input.value = value;
        } else if (type === 'TRUE_FALSE') {
            const select = questionDiv.querySelector(`select[name="q_${qid}"]`);
            if (select) select.value = value;
        } else if (type === 'SUBJECTIVE') {
            const textarea = questionDiv.querySelector(`textarea[name="q_${qid}"]`);
            if (textarea) textarea.value = value;
        }

        // 如果考试已批阅，显示正确答案和批阅状态
        if (exam.graded === true) {
            const question = exam.questions.find(q => q.question.id === qid);
            if (question && question.question.correctAnswer) {
                let correctAnswerText = question.question.correctAnswer;
                let isCorrect = false;
                
                // 比较学生答案和正确答案
                if (type === 'SINGLE') {
                    // 学生答案是选项文本，需要转换为字母比较
                    const studentAnswerLetter = question.question.optionContents.findIndex(opt => 
                        opt === value || (value && value.includes(opt))
                    );
                    const correctLetter = correctAnswerText.trim();
                    isCorrect = studentAnswerLetter !== -1 && 
                               String.fromCharCode(65 + studentAnswerLetter) === correctLetter;
                } else if (type === 'MULTI') {
                    // 多选题比较
                    const studentAnswers = value.split(',').map(a => a.trim());
                    const correctAnswers = correctAnswerText.split(',').map(a => a.trim());
                    isCorrect = studentAnswers.length === correctAnswers.length &&
                               studentAnswers.every(a => correctAnswers.includes(a));
                } else if (type === 'FILL' || type === 'SUBJECTIVE') {
                    // 填空题和主观题严格比较
                    isCorrect = value.trim() === correctAnswerText.trim();
                } else if (type === 'TRUE_FALSE') {
                    isCorrect = value === correctAnswerText;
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
            }
        }
    });
}

function renderSubmissionInfo(exam) {
    const container = document.getElementById('questions-container');
    if (!container) return;
    let html = `<div class="submission-info" style="background:#f6f8fa; padding:12px; border-radius:8px; margin-bottom:20px; border-left:4px solid #1677ff;">`;
    if (exam.graded === true) {
        html += `<p><strong>批阅状态：</strong>已批阅`;
        // 显示得分
        if (exam.score !== null && exam.score !== undefined) {
            html += `　<span style="color:#52c41a;">得分：${exam.score}分</span>`;
        }
        html += `</p>`;
    } else {
        html += `<p><strong>状态：</strong>已提交，正在等待批阅</p>`;
    }
    html += '</div>';
    container.insertAdjacentHTML('beforebegin', html);
}

function computeExamStatus(startTime, endTime) {
    const now = new Date();
    const start = startTime ? new Date(startTime) : null;
    const end = endTime ? new Date(endTime) : null;
    if (start && now < start) {
        return { key: 'not_started', display: '未开始', className: 'status-draft' };
    }
    if (end && now > end) {
        return { key: 'ended', display: '已结束', className: 'status-closed' };
    }
    return { key: 'in_progress', display: '进行中', className: 'status-published' };
}

function startCountdown(endTime) {
    const end = new Date(endTime).getTime();
    const container = document.getElementById('countdown-container');
    const timer = document.getElementById('countdown-timer');

    if (!container || !timer) return;

    container.style.display = '';

    function updateDisplay() {
        const diff = end - Date.now();

        if (diff <= 0) {
            timer.textContent = '00:00:00';
            container.className = '';
            clearInterval(countdownInterval);
            clearTimeout(countdownSubmitTimeout);
            forceSubmit();
            return;
        }

        const h = Math.floor(diff / 3600000);
        const m = Math.floor((diff % 3600000) / 60000);
        const s = Math.floor((diff % 60000) / 1000);
        timer.textContent =
            String(h).padStart(2, '0') + ':' +
            String(m).padStart(2, '0') + ':' +
            String(s).padStart(2, '0');

        if (diff <= 300000) {
            container.className = 'danger';
        } else if (diff <= 900000) {
            container.className = 'warning';
        } else {
            container.className = '';
        }
    }

    function scheduleSubmit() {
        const diff = end - Date.now();
        if (diff <= 0) {
            clearInterval(countdownInterval);
            updateDisplay();
            return;
        }
        clearTimeout(countdownSubmitTimeout);
        // 在考试真正结束时触发自动提交
        countdownSubmitTimeout = setTimeout(function() {
            clearInterval(countdownInterval);
            updateDisplay(); // updateDisplay 内 diff<=0 时会调用 forceSubmit()
        }, Math.max(100, diff));
    }

    updateDisplay();
    countdownInterval = setInterval(updateDisplay, 1000);
    scheduleSubmit();

    visibilityHandler = function() {
        if (!document.hidden) {
            updateDisplay();
            scheduleSubmit();
        }
    };
    document.addEventListener('visibilitychange', visibilityHandler);
}

function forceSubmit() {
    if (isAutoSubmitting) return;
    isAutoSubmitting = true;

    if (countdownInterval) clearInterval(countdownInterval);

    showMessage('考试时间已到，正在自动提交...', 'info');
    disableAnswerInputs();
    hideSubmitButton();

    const answers = collectAnswers();

    fetch('/student/exam/submit', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ examId: examId, answers })
    })
    .then(res => res.json())
    .then(data => {
        if (data.success) {
            clearTimeout(countdownSubmitTimeout);
            if (visibilityHandler) {
                document.removeEventListener('visibilitychange', visibilityHandler);
            }
            showMessage('考试时间已到，已自动提交！', 'success');
            setTimeout(() => window.location.reload(), 2000);
        } else {
            showMessage('自动提交失败：' + (data.message || '请手动提交'), 'error');
            isAutoSubmitting = false;
            const submitBtn = document.getElementById('submitExam');
            if (submitBtn) {
                submitBtn.style.display = 'block';
                submitBtn.textContent = '立即提交';
            }
            enableAnswerInputs();
        }
    })
    .catch(err => {
        console.error(err);
        showMessage('网络错误，自动提交失败，请立即手动提交', 'error');
        isAutoSubmitting = false;
        const submitBtn = document.getElementById('submitExam');
        if (submitBtn) {
            submitBtn.style.display = 'block';
            submitBtn.textContent = '立即提交';
        }
        enableAnswerInputs();
    });
}

function hideSubmitButton() {
    const btn = document.getElementById('submitExam');
    if (btn) btn.style.display = 'none';
}

function disableAnswerInputs() {
    document.querySelectorAll('input, textarea, select').forEach(el => el.disabled = true);
}

function enableAnswerInputs() {
    document.querySelectorAll('input, textarea, select').forEach(el => el.disabled = false);
}

function collectAnswers() {
    const answers = [];
    document.querySelectorAll('.question-item').forEach(item => {
        const qid = item.getAttribute('data-question-id');
        const type = item.getAttribute('data-type');
        if (!qid || !type) return;
        let answer = '';

        if (type === 'SINGLE') {
            const checked = item.querySelector(`input[name="q_${qid}"]:checked`);
            answer = checked ? checked.value : '';
        } else if (type === 'MULTI') {
            const selected = Array.from(item.querySelectorAll(`input[name="q_${qid}"]:checked`)).map(cb => cb.value);
            answer = selected.join(',');
        } else if (type === 'FILL') {
            const input = item.querySelector(`input[name="q_${qid}"]`);
            answer = input ? input.value.trim() : '';
        } else if (type === 'TRUE_FALSE') {
            const select = item.querySelector(`select[name="q_${qid}"]`);
            answer = select ? select.value : '';
        } else if (type === 'SUBJECTIVE') {
            const textarea = item.querySelector(`textarea[name="q_${qid}"]`);
            answer = textarea ? textarea.value.trim() : '';
        }

        if (answer !== '') {
            answers.push({ questionId: parseInt(qid, 10), answer });
        }
    });
    return answers;
}

function validateForm() {
    let valid = true;
    document.querySelectorAll('.question-item').forEach(item => {
        const qid = item.getAttribute('data-question-id');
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
            valid = false;
        } else {
            item.style.borderLeft = '4px solid #67c23a';
        }
    });
    return valid;
}

function submitExam() {
    const statusInfo = computeExamStatus(examStartTime, examEndTime);
    if (statusInfo.key !== 'in_progress') {
        showMessage('当前考试不可提交', 'error');
        return;
    }
    if (!validateForm()) {
        showMessage('请完成所有题目后再提交', 'error');
        return;
    }
    if (!confirm('确认提交考试？提交后不可修改。')) return;

    const answers = collectAnswers();
    if (answers.length === 0) {
        showMessage('请先作答后再提交', 'error');
        return;
    }

    fetch('/student/exam/submit', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ examId: examId, answers })
    })
    .then(res => res.json())
    .then(data => {
        if (data.success) {
            clearInterval(countdownInterval);
            clearTimeout(countdownSubmitTimeout);
            if (visibilityHandler) {
                document.removeEventListener('visibilitychange', visibilityHandler);
            }
            showMessage('提交成功！', 'success');
            setTimeout(() => window.location.reload(), 1200);
        } else {
            showMessage(data.message || '提交失败', 'error');
        }
    })
    .catch(err => {
        console.error(err);
        showMessage('网络错误，请重试', 'error');
    });
}

function renderError(message) {
    const container = document.getElementById('questions-container');
    if (container) {
        container.innerHTML = `<div class="empty-tip">${escapeHtml(message)}</div>`;
    }
    hideSubmitButton();
}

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
