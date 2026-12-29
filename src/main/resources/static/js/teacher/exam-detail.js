// 考试详情页面的交互逻辑

// 页面加载时执行
window.addEventListener('DOMContentLoaded', function() {
    // 查看提交详情按钮点击事件
    document.querySelectorAll('.btn-view-submission').forEach(button => {
        button.addEventListener('click', function() {
            const submissionId = this.getAttribute('data-submission-id');
            loadSubmissionDetail(submissionId);
        });
    });
    
    // 关闭详情按钮点击事件
    if (document.getElementById('close-detail')) {
        document.getElementById('close-detail').addEventListener('click', function() {
            document.getElementById('submission-detail').style.display = 'none';
        });
    }
    
    // 提交批阅按钮点击事件
    if (document.getElementById('submit-grade')) {
        document.getElementById('submit-grade').addEventListener('click', function() {
            submitGrade();
        });
    }
    
    // 如果当前标签页是统计标签页，加载统计数据
    if (window.location.href.includes('tab=statistics')) {
        loadStatistics();
    }
});

// 加载提交详情
function loadSubmissionDetail(submissionId) {
    fetch(`/teacher/course/exam/submission-detail/${submissionId}`)
        .then(response => response.json())
        .then(data => {
            // 填充提交信息
            document.getElementById('student-account').textContent = data.submission.studentAccount;
            document.getElementById('submit-time').textContent = formatDateTime(data.submission.submitTime);
            document.getElementById('submission-status').textContent = data.submission.graded ? '已批阅' : '未批阅';
            
            // 填充题目列表
            const questionsContainer = document.getElementById('questions-container');
            questionsContainer.innerHTML = '';
            
            // 构建题目分数映射
            window.scores = {};
            
            // 遍历提交详情（包含学生答案和题目信息）
            data.details.forEach((detail, index) => {
                const question = detail.question;
                const studentAnswer = detail.answer || '';
                const questionScore = detail.question.score || 0;
                
                const questionItem = document.createElement('div');
                questionItem.className = 'question-item';
                questionItem.setAttribute('data-question-id', question.id);
                
                // 获取题型名称
                let typeName = '';
                if (question.type === 'SINGLE') typeName = '单选题';
                else if (question.type === 'MULTI') typeName = '多选题';
                else if (question.type === 'TRUE_FALSE') typeName = '判断题';
                else if (question.type === 'FILL') typeName = '填空题';
                else if (question.type === 'SUBJECTIVE') typeName = '主观题';
                else typeName = '其他题型';
                
                questionItem.innerHTML = `
                    <div class="question-header">
                        <span class="question-number">第${index + 1}题</span>
                        <span class="question-type">${typeName}</span>
                        <span class="question-score">${questionScore}分</span>
                    </div>
                    <div class="question-content">${question.content}</div>
                `;
                
                // 添加选项（选择题）
                if (question.type === 'SINGLE' || question.type === 'MULTI') {
                    const optionsDiv = document.createElement('div');
                    optionsDiv.className = 'question-options';
                    if (question.optionContents) {
                        question.optionContents.forEach((option, optIndex) => {
                            const optionItem = document.createElement('div');
                            optionItem.className = 'option-item';
                            const optionLabel = String.fromCharCode(65 + optIndex); // A, B, C, ...
                            optionItem.innerHTML = `
                                <span class="option-label">${optionLabel}</span>
                                <span class="option-content">${option}</span>
                            `;
                            optionsDiv.appendChild(optionItem);
                        });
                    }
                    questionItem.appendChild(optionsDiv);
                }
                
                // 添加学生答案
                const studentAnswerDiv = document.createElement('div');
                studentAnswerDiv.className = 'student-answer';
                
                // 格式化学生答案（显示选项和对应内容）
                let formattedStudentAnswer = studentAnswer;
                if ((question.type === 'SINGLE' || question.type === 'MULTI') && question.optionContents) {
                    // 对于选择题，显示选项和对应内容
                    const answerLabels = studentAnswer.split(',').map(label => label.trim());
                    const answerTexts = answerLabels.map(label => {
                        let result = label;
                        
                        // 检查是否是选项字母（如 "B"）
                        const index = label.charCodeAt(0) - 65; // A->0, B->1, ...
                        if (index >= 0 && index < question.optionContents.length) {
                            result = `${label}. ${question.optionContents[index]}`;
                        } else {
                            // 检查是否是选项内容（如 "曹雪芹"）
                            const contentIndex = question.optionContents.findIndex(content => content === label);
                            if (contentIndex >= 0) {
                                const optionLabel = String.fromCharCode(65 + contentIndex); // 0->A, 1->B, ...
                                result = `${optionLabel}. ${label}`;
                            }
                        }
                        
                        return result;
                    });
                    formattedStudentAnswer = answerTexts.join(', ');
                }
                
                studentAnswerDiv.innerHTML = `
                    <label>学生答案：</label>
                    <span>${formattedStudentAnswer}</span>
                `;
                questionItem.appendChild(studentAnswerDiv);
                
                // 添加正确答案
                const correctAnswerDiv = document.createElement('div');
                correctAnswerDiv.className = 'correct-answer';
                let correctAnswerText = question.correctAnswer;
                
                // 格式化正确答案（显示选项和对应内容）
                if ((question.type === 'SINGLE' || question.type === 'MULTI') && question.optionContents) {
                    const answerLabels = correctAnswerText.split(',').map(label => label.trim());
                    const answerTexts = answerLabels.map(label => {
                        const index = label.charCodeAt(0) - 65; // A->0, B->1, ...
                        if (index >= 0 && index < question.optionContents.length) {
                            return `${label}. ${question.optionContents[index]}`;
                        }
                        return label;
                    });
                    correctAnswerText = answerTexts.join(', ');
                } else if (question.type === 'TRUE_FALSE') {
                    correctAnswerText = correctAnswerText === 'true' ? '正确' : '错误';
                }
                
                correctAnswerDiv.innerHTML = `
                    <label>正确答案：</label>
                    <span>${correctAnswerText}</span>
                `;
                questionItem.appendChild(correctAnswerDiv);
                
                // 添加批阅结果
                const gradeDiv = document.createElement('div');
                gradeDiv.className = 'grade-result';
                
                let resultText, resultClass, isCorrect = false;
                
                // 自动批阅选择题
                const questionType = question.type ? question.type.toUpperCase() : '';
                if (questionType === 'SINGLE' || questionType === 'MULTI' || questionType === 'TRUE_FALSE') {
                    // 比较答案（支持不同格式的答案）
                    isCorrect = false;
                    
                    console.log('===== 自动批阅调试 =====');
                    console.log('题目ID:', question.id);
                    console.log('题目类型:', questionType);
                    console.log('学生答案:', studentAnswer);
                    console.log('正确答案:', question.correctAnswer);
                    if (question.optionContents) {
                        console.log('选项内容:', question.optionContents);
                    }
                    
                    if (questionType === 'TRUE_FALSE') {
                        // 判断题比较
                        const normalizedStudentAnswer = studentAnswer.trim().toLowerCase();
                        const normalizedCorrectAnswer = question.correctAnswer.trim().toLowerCase();
                        isCorrect = normalizedStudentAnswer === normalizedCorrectAnswer || 
                                   normalizedStudentAnswer === (normalizedCorrectAnswer === 'true' ? '正确' : '错误') ||
                                   (normalizedStudentAnswer === '正确' && normalizedCorrectAnswer === 'true') ||
                                   (normalizedStudentAnswer === '错误' && normalizedCorrectAnswer === 'false');
                        
                        console.log('判断题比较结果:', isCorrect);
                    } else if (questionType === 'SINGLE' || questionType === 'MULTI') {
                        // 选择题比较（支持选项字母和选项内容）
                        // 提取正确答案中的选项字母
                        const correctOptions = extractOptions(question.correctAnswer);
                        console.log('正确选项字母:', correctOptions);
                        
                        // 提取学生答案中的选项字母
                        let studentOptions = extractOptions(studentAnswer);
                        console.log('学生选项字母:', studentOptions);
                        
                        // 关键修复：检查学生答案是否是完整的选项内容（从选项列表中）
                        const isStudentAnswerOptionContent = question.optionContents && question.optionContents.some(opt => opt === studentAnswer.trim());
                        console.log('是否是选项内容:', isStudentAnswerOptionContent);
                        
                        // 如果学生答案是完整的选项内容，则优先按内容匹配
                        if (isStudentAnswerOptionContent && question.optionContents) {
                            console.log('学生答案是选项内容，按内容匹配');
                            studentOptions = [];
                            question.optionContents.forEach((content, index) => {
                                if (content === studentAnswer.trim()) {
                                    studentOptions.push(String.fromCharCode(65 + index)); // A, B, C, ...
                                    console.log('匹配到选项内容:', content, '->', String.fromCharCode(65 + index));
                                }
                            });
                        }
                        
                        // 比较选项集合
                        isCorrect = arraysEqual(studentOptions, correctOptions);
                        console.log('最终比较结果:', isCorrect);
                    }
                    
                    window.scores[question.id.toString()] = isCorrect ? questionScore : 0;
                    resultText = isCorrect ? '正确' : '错误';
                    resultClass = isCorrect ? 'grade-correct' : 'grade-incorrect';
                    console.log('===== 自动批阅结束 =====');
                } else {
                    // 填空和主观题默认未批阅
                    window.scores[question.id] = 0; // 默认错误，需要教师手动批改
                    resultText = '未批阅';
                    resultClass = 'grade-pending';
                }
                
                gradeDiv.innerHTML = `
                    <label>批阅结果：</label>
                    <span class="${resultClass}">${resultText}</span>
                `;
                questionItem.appendChild(gradeDiv);
                
                questionsContainer.appendChild(questionItem);
            });
            
            // 为填空和主观题添加批阅结果选择
            document.querySelectorAll('.question-item').forEach(item => {
                const questionType = item.querySelector('.question-type').textContent;
                if (questionType === '填空题' || questionType === '主观题') {
                    const gradeDiv = item.querySelector('.grade-result');
                    const questionId = item.getAttribute('data-question-id');
                    const questionScore = parseFloat(item.querySelector('.question-score').textContent);
                    // 添加正确/错误选择按钮
                    gradeDiv.innerHTML += `
                        <div class="grade-buttons">
                            <button class="btn-grade-correct" data-question-id="${questionId}" data-score="${questionScore}">正确</button>
                            <button class="btn-grade-incorrect" data-question-id="${questionId}" data-score="0">错误</button>
                        </div>
                    `;
                }
            });
            
            // 添加批阅按钮事件监听
            document.querySelectorAll('.btn-grade-correct').forEach(button => {
                button.addEventListener('click', function() {
                    const questionId = this.getAttribute('data-question-id');
                    const score = parseFloat(this.getAttribute('data-score'));
                    window.scores[questionId] = score;
                    const gradeResult = this.closest('.grade-result');
                    gradeResult.querySelector('span').textContent = '正确';
                    gradeResult.querySelector('span').className = 'grade-correct';
                    updateTotalScore();
                });
            });
            
            document.querySelectorAll('.btn-grade-incorrect').forEach(button => {
                button.addEventListener('click', function() {
                    const questionId = this.getAttribute('data-question-id');
                    const score = parseFloat(this.getAttribute('data-score'));
                    window.scores[questionId] = score;
                    const gradeResult = this.closest('.grade-result');
                    gradeResult.querySelector('span').textContent = '错误';
                    gradeResult.querySelector('span').className = 'grade-incorrect';
                    updateTotalScore();
                });
            });
            
            // 更新总分
            updateTotalScore();
            
            // 显示提交详情
            document.getElementById('submission-detail').style.display = 'block';
            
            // 保存当前提交ID
            window.currentSubmissionId = submissionId;
        })
        .catch(error => {
            console.error('加载提交详情失败:', error);
        });
}

// 更新总分
function updateTotalScore() {
    let totalScore = 0;
    for (const questionId in window.scores) {
        totalScore += window.scores[questionId];
    }
    document.getElementById('total-score').textContent = totalScore.toFixed(1);
}

// 提取选项字母（从不同格式的答案中）
function extractOptions(answer) {
    // 确保 answer 是字符串
    if (!answer || typeof answer !== 'string') {
        return [];
    }
    
    // 提取所有大写字母（A-Z）
    const letters = answer.match(/[A-Z]/g) || [];
    // 去重并排序
    return [...new Set(letters)].sort();
}

// 比较两个数组是否相等
function arraysEqual(a, b) {
    if (a.length !== b.length) return false;
    for (let i = 0; i < a.length; i++) {
        if (a[i] !== b[i]) return false;
    }
    return true;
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

// 提交批阅
function submitGrade() {
    const submissionId = window.currentSubmissionId;
    
    // 计算总分
    let totalScore = 0;
    for (const questionId in window.scores) {
        totalScore += window.scores[questionId];
    }
    
    // 转换分数为 Double 类型
    const scoresDouble = {};
    for (const questionId in window.scores) {
        scoresDouble[questionId] = parseFloat(window.scores[questionId]);
    }
    
    fetch(`/teacher/course/exam/grade/${submissionId}`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify({
            scores: scoresDouble,
            totalScore: parseFloat(totalScore) // 传递总分，转换为 Double 类型
        })
    }) .then(response => {
        if (response.ok) {
            alert('批阅成功！');
            // 刷新页面
            location.reload();
        } else {
            // 获取错误信息
            response.text().then(errorText => {
                console.error('批阅失败:', errorText);
                alert('批阅失败，请重试。错误信息: ' + errorText);
            });
        }
    })
    .catch(error => {
        console.error('提交批阅失败:', error);
        alert('批阅失败，请重试。');
    });
}

// 加载统计数据
function loadStatistics() {
    // 从URL中获取考试ID
    const urlParams = new URLSearchParams(window.location.search);
    const examId = urlParams.get('examId') || window.location.pathname.split('/').pop();
    
    // 加载统计数据
    fetch(`/teacher/course/exam/statistics/${examId}`)
        .then(response => response.json())
        .then(data => {
            renderStatistics(data);
        })
        .catch(error => {
            console.error('加载统计数据失败:', error);
            document.getElementById('statistics-container').innerHTML = '<div class="error">加载统计数据失败</div>';
        });
}

// 渲染统计数据
function renderStatistics(statistics) {
    const container = document.getElementById('statistics-container');
    
    if (Object.keys(statistics).length === 0) {
        container.innerHTML = '<div class="no-data">暂无统计数据</div>';
        return;
    }
    
    let html = '';
    
    // 遍历每道题的统计数据
    Object.entries(statistics).forEach(([questionOrder, stats]) => {
        const errorCount = stats.errorCount;
        const optionCounts = stats.optionCounts;
        const content = stats.content;
        const type = stats.type;
        const correctAnswer = stats.correctAnswer;
        const optionContents = stats.optionContents;
        
        html += `
            <div class="question-statistics">
                <h4>题目 ${questionOrder}</h4>
                <div class="question-content">${content}</div>
                `;
        
        // 显示选项（如果有）
        if (optionContents && optionContents.length > 0) {
            html += `
                <div class="question-options">
                    `;
            
            optionContents.forEach((option, index) => {
                const optionLabel = String.fromCharCode(65 + index); // A, B, C, ...
                html += `
                    <div class="option-item">
                        <span class="option-label">${optionLabel}</span>
                        <span class="option-content">${option}</span>
                    </div>
                    `;
            });
            
            html += `
                </div>
                `;
        }
        
        // 显示正确答案
        html += `
            <div class="correct-answer">
                <label>正确答案：</label>
                <span>${correctAnswer}</span>
            </div>
            `;
        
        // 显示错误人数
        html += `
            <div class="stat-item">
                <label>错误人数：</label>
                <span>${errorCount}</span>
            </div>
            `;
        
        // 如果是选择题，显示每个选项的选择人数
        if (Object.keys(optionCounts).length > 0) {
            html += `
                <div class="option-stats">
                    <h5>选项统计：</h5>
                    <div class="option-counts">
                        `;
            
            // 遍历每个选项的选择人数
            Object.entries(optionCounts).forEach(([option, count]) => {
                html += `
                    <div class="option-count-item">
                        <span class="option-label">${option}</span>
                        <span class="option-count">${count} 人</span>
                    </div>
                    `;
            });
            
            html += `
                    </div>
                </div>
                `;
        }
        
        html += `
            </div>
            `;
    });
    
    container.innerHTML = html;
}