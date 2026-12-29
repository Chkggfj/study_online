document.addEventListener('DOMContentLoaded', function () {

    const typeInput = document.getElementById('type');
    const questionListDiv = document.getElementById('questionList');
    const addQuestionBtn = document.getElementById('addQuestion');
    const saveExamDraftBtn = document.getElementById('saveExamDraft');
    const questionScoreInput = document.getElementById('questionScore');

    let questions = [];
    let editingQuestionIndex = null;

    function resetFormFields() {
        document.getElementById('content').value = '';
        document.querySelectorAll('.opt-input').forEach(inp => inp.value = '');
        document.getElementById('singleSelect').selectedIndex = 0;
        document.querySelectorAll('#multiAnswer input[type="checkbox"]').forEach(cb => cb.checked = false);
        document.getElementById('fillAnswer').value = '';
        document.getElementById('tfAnswer').selectedIndex = 0;
        if (questionScoreInput) questionScoreInput.value = '2.0';
    }

    function toggleInputsByType(type) {
        const isChoice = (type === 'SINGLE' || type === 'MULTI');
        document.getElementById('optionBox').style.display = isChoice ? 'block' : 'none';
        document.getElementById('singleAnswer').style.display = (type === 'SINGLE') ? 'block' : 'none';
        document.getElementById('multiAnswer').style.display = (type === 'MULTI') ? 'block' : 'none';
        document.getElementById('fillBox').style.display = (type === 'FILL' || type === 'SUBJECTIVE') ? 'block' : 'none';
        document.getElementById('tfBox').style.display = (type === 'TRUE_FALSE') ? 'block' : 'none';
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
        if (!questionListDiv) return;
        if (questions.length === 0) {
            questionListDiv.innerHTML = '';
            return;
        }

        let html = '';
        questions.forEach((q, idx) => {
            let preview = q.content.length > 30 ? q.content.substring(0, 30) + '...' : q.content;
            let typeName = getTypeName(q.type);
            let scoreDisplay = q.score ? Number(q.score).toFixed(1) : '0';
            let tag = q.dbQuestionId ? '<small style="color:#1677ff">已入库</small>' : '<small style="color:#999">新建</small>';
            html += `
                <div class="question-item" data-index="${idx}" style="cursor: pointer;">
                    <div class="question-preview">
                        <strong>[${typeName}]</strong> ${preview}
                        <span style="float:right; color:#f00; font-weight:bold;">${scoreDisplay}分</span>
                        <div>${tag}</div>
                    </div>
                    <button type="button" class="delete-question-btn" data-index="${idx}" style="background: #ff4d4f; color: white; border: none; border-radius: 4px; padding: 4px 8px; cursor: pointer; font-size: 12px; margin-top: 5px;">删除</button>
                </div>
            `;
        });
        questionListDiv.innerHTML = html;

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

    function editQuestion(index) {
        const question = questions[index];
        if (!question) return;

        // 设置题型并切换到对应表单
        typeInput.value = question.type;
        document.querySelectorAll('.type-btn').forEach(btn => {
            btn.classList.toggle('active', btn.dataset.type === question.type);
        });

        // 切换表单显示
        toggleInputsByType(question.type);

        // 回填题干
        document.getElementById('content').value = question.content;

        // 回填分数
        if (questionScoreInput) questionScoreInput.value = question.score ? question.score : '2.0';

        // 回填选项（选择题）
        if ((question.type === 'SINGLE' || question.type === 'MULTI') && question.optionContents) {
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
            document.querySelectorAll('#multiAnswer input:checked').forEach(cb => cb.checked = false);
            // 根据正确答案勾选
            if (question.correctAnswer) {
                const answers = question.correctAnswer.split(',');
                answers.forEach(ans => {
                    const checkbox = document.querySelector(`#multiAnswer input[value="${ans}"]`);
                    if (checkbox) checkbox.checked = true;
                });
            }
        } else if (question.type === 'FILL' || question.type === 'SUBJECTIVE') {
            document.getElementById('fillAnswer').value = question.correctAnswer || '';
        } else if (question.type === 'TRUE_FALSE') {
            document.getElementById('tfAnswer').value = question.correctAnswer || 'true';
        }

        // 存储当前编辑的题目索引，用于后续更新
        editingQuestionIndex = index;

        // 改变添加按钮文本为"更新题目"
        if (addQuestionBtn) addQuestionBtn.innerText = '更新题目';
    }

    function addQuestion() {
        let type = typeInput.value;
        let content = document.getElementById('content').value.trim();

        if (!content) {
            alert('请输入题干');
            return;
        }

        let score = parseFloat(questionScoreInput.value);
        if (isNaN(score) || score <= 0) {
            alert('请输入有效的本题分数（大于0）');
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
        } else if (type === 'MULTI') {
            const checked = Array.from(document.querySelectorAll('#multiAnswer input:checked'))
                .map(cb => cb.value);
            if (checked.length === 0) {
                alert('请选择答案');
                return;
            }
            correctAnswer = checked.join(',');
        } else if (type === 'FILL') {
            correctAnswer = document.getElementById('fillAnswer').value.trim();
            if (!correctAnswer) {
                alert('请填写填空答案');
                return;
            }
        } else if (type === 'TRUE_FALSE') {
            correctAnswer = document.getElementById('tfAnswer').value;
        } else if (type === 'SUBJECTIVE') {
            correctAnswer = document.getElementById('fillAnswer').value.trim() || '（主观题）';
        }

        const questionData = {
            type,
            content,
            optionContents: options,
            correctAnswer,
            creatorId: Number(document.getElementById('teacherId').value),
            source: 'exam',
            score,
            dbQuestionId: undefined
        };

        // 检查是否在编辑模式
        if (editingQuestionIndex !== null) {
            // 更新现有题目
            questions[editingQuestionIndex] = questionData;
            editingQuestionIndex = null;
            if (addQuestionBtn) addQuestionBtn.innerText = '添加题目';
        } else {
            // 添加新题目
            questions.push(questionData);
        }

        renderQuestionList();
        resetFormFields();
        toggleInputsByType(type);
    }

    function loadEditData() {
        const examIdInput = document.getElementById('examId');
        const raw = examIdInput && examIdInput.value ? examIdInput.value.trim() : '';
        if (!raw) return;

        fetch(`/teacher/course/exam/edit-data?examId=${encodeURIComponent(raw)}`)
            .then(res => res.json())
            .then(body => {
                if (!body.success) {
                    alert(body.message || '加载失败');
                    return;
                }
                const data = body.data;
                if (!data) return;
                document.getElementById('examTitle').value = data.title || '';
                document.getElementById('totalScore').value = data.totalScore != null ? data.totalScore : '';
                questions = (data.questions || []).map(row => ({
                    type: row.type,
                    content: row.content,
                    optionContents: row.optionContents || [],
                    correctAnswer: row.correctAnswer || '',
                    creatorId: Number(document.getElementById('teacherId').value),
                    source: 'exam',
                    score: row.score != null ? row.score : 2,
                    dbQuestionId: row.questionId
                }));
                renderQuestionList();
            })
            .catch(err => {
                console.error(err);
                alert('加载考试失败');
            });
    }

    function saveExamDraft() {
        if (questions.length === 0) {
            alert('请先添加题目');
            return;
        }

        const title = document.getElementById('examTitle').value.trim();
        if (!title) {
            alert('请填写考试标题');
            return;
        }

        const totalScore = parseFloat(document.getElementById('totalScore').value);
        if (isNaN(totalScore) || totalScore <= 0) {
            alert('请填写有效的总分');
            return;
        }

        const sumScore = questions.reduce((sum, q) => sum + Number(q.score), 0);
        if (Math.abs(sumScore - totalScore) > 0.01) {
            if (!confirm(`各题总分之和为 ${sumScore.toFixed(1)}，与输入的总分 ${totalScore} 不一致，是否继续？`)) {
                return;
            }
        }

        const courseId = Number(document.getElementById('courseId').value);
        const teacherId = Number(document.getElementById('teacherId').value);
        const examIdEl = document.getElementById('examId');
        let existingExamId = examIdEl.value && examIdEl.value.trim() ? Number(examIdEl.value.trim()) : null;

        const newQuestions = questions.filter(q => !q.dbQuestionId);
        const questionDtos = newQuestions.map(q => ({
            content: q.content,
            type: q.type,
            optionContents: q.optionContents || [],
            correctAnswer: q.correctAnswer,
            creatorId: q.creatorId,
            source: q.source
        }));

        function buildExamPayload(savedNewIds) {
            let ni = 0;
            const examQuestions = questions.map((q, idx) => {
                const qid = q.dbQuestionId ? q.dbQuestionId : savedNewIds[ni++];
                return {
                    question: { id: qid },
                    orderIndex: idx + 1,
                    score: q.score
                };
            });
            return {
                examId: existingExamId,
                title,
                totalScore,
                teacherId,
                courseId,
                questions: examQuestions
            };
        }

        function postCreate(examDto) {
            return fetch('/teacher/course/exam/create', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(examDto)
            }).then(res => res.json());
        }

        if (newQuestions.length === 0) {
            postCreate(buildExamPayload([]))
                .then(data => {
                    if (data.success === false) {
                        alert(data.message || '保存失败');
                        return;
                    }
                    if (data.examId && examIdEl) examIdEl.value = String(data.examId);
                    alert('保存成功');
                    window.location.href = `/teacher/course/detail/${courseId}?type=exam`;
                })
                .catch(err => {
                    console.error(err);
                    alert('保存失败');
                });
            return;
        }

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
                if (!Array.isArray(savedIds) || savedIds.length !== newQuestions.length) {
                    throw new Error('题目保存返回数据异常');
                }
                let k = 0;
                questions.forEach(q => {
                    if (!q.dbQuestionId) {
                        q.dbQuestionId = savedIds[k++];
                    }
                });
                const examDto = buildExamPayload([]);
                return postCreate(examDto);
            })
            .then(data => {
                if (data.success === false) {
                    alert(data.message || '保存失败');
                    return;
                }
                if (data.examId && examIdEl) examIdEl.value = String(data.examId);
                alert('保存成功');
                window.location.href = `/teacher/course/detail/${courseId}?type=exam`;
            })
            .catch(err => {
                console.error(err);
                alert('保存失败: ' + (err.message || ''));
            });
    }

    addQuestionBtn?.addEventListener('click', addQuestion);
    saveExamDraftBtn?.addEventListener('click', saveExamDraft);

    document.querySelectorAll('.type-btn').forEach(btn => {
        btn.addEventListener('click', () => {
            document.querySelectorAll('.type-btn').forEach(b => b.classList.remove('active'));
            btn.classList.add('active');

            let type = btn.dataset.type;
            typeInput.value = type;

            // 重置编辑状态
            editingQuestionIndex = null;
            if (addQuestionBtn) addQuestionBtn.innerText = '添加题目';

            resetFormFields();
            toggleInputsByType(type);
        });
    });

    resetFormFields();
    toggleInputsByType('SINGLE');
    renderQuestionList();
    loadEditData();
});
