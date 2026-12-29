/**
 * 课程详情页 — 考试：发布、修改时间、跳转编辑、删除
 */
document.addEventListener('DOMContentLoaded', function () {
    console.log('DOM 加载完成，开始初始化考试事件监听器');
    const wrapper = document.querySelector('.exam-list-wrapper');
    console.log('找到的 exam-list-wrapper 元素:', wrapper);
    if (!wrapper) {
        console.log('未找到 exam-list-wrapper 元素，退出初始化');
        return;
    }

    wrapper.addEventListener('click', function (e) {
        console.log('检测到点击事件，目标元素:', e.target);
        // 检查是否点击了按钮，如果是则处理按钮事件
        const publishBtn = e.target.closest('.exam-publish-btn');
        if (publishBtn) {
            console.log('点击了发布按钮');
            e.stopPropagation();
            const examId = publishBtn.getAttribute('data-exam-id');
            const courseId = publishBtn.getAttribute('data-course-id');
            if (examId && courseId) openExamPublishModal(examId, courseId);
            return;
        }

        const editQ = e.target.closest('.exam-edit-questions-btn');
        if (editQ) {
            console.log('点击了编辑题目按钮');
            e.stopPropagation();
            const examId = editQ.getAttribute('data-exam-id');
            const courseId = editQ.getAttribute('data-course-id');
            if (examId && courseId) {
                window.location.href = `/teacher/course/exam/create-page?courseId=${courseId}&examId=${examId}`;
            }
            return;
        }

        const editSch = e.target.closest('.exam-edit-schedule-btn');
        if (editSch) {
            console.log('点击了修改时间按钮');
            e.stopPropagation();
            const row = editSch.closest('.exam-row');
            if (!row) return;
            const examId = row.getAttribute('data-exam-id');
            const courseId = row.getAttribute('data-course-id');
            const start = row.getAttribute('data-exam-start') || '';
            const end = row.getAttribute('data-exam-end') || '';
            if (examId && courseId) openExamScheduleModal(examId, courseId, start, end);
            return;
        }

        const del = e.target.closest('.exam-delete-btn');
        if (del) {
            console.log('点击了删除按钮');
            e.stopPropagation();
            const examId = del.getAttribute('data-exam-id');
            const courseId = del.getAttribute('data-course-id');
            if (examId && courseId) deleteExam(examId, courseId);
            return;
        }

        // 检查是否点击了考试条目本身，如果是则跳转到考试详情页面
        const examRow = e.target.closest('.exam-row');
        console.log('找到的 exam-row 元素:', examRow);
        if (examRow) {
            const examId = examRow.getAttribute('data-exam-id');
            console.log('获取到的 examId:', examId);
            if (examId) {
                const redirectUrl = `/teacher/course/exam/detail-page/${examId}?tab=detail`;
                console.log('准备跳转到:', redirectUrl);
                window.location.href = redirectUrl;
            } else {
                console.log('未获取到 examId');
            }
        } else {
            console.log('未找到 exam-row 元素');
        }
    });
});

function loadExamClassSelect(courseId, selectEl, callback) {
    fetch(`/teacher/course/exam/classList?courseId=${courseId}`)
        .then(res => res.json())
        .then(data => {
            selectEl.innerHTML = '';
            data.forEach(c => {
                const opt = document.createElement('option');
                opt.value = c.id;
                opt.textContent = c.className;
                selectEl.appendChild(opt);
            });
            if (callback) callback();
        })
        .catch(err => console.error('加载班级失败', err));
}

function openExamPublishModal(examId, courseId) {
    document.getElementById('examPublishExamId').value = examId;
    document.getElementById('examPublishCourseId').value = courseId;
    document.getElementById('examPublishStartTime').value = '';
    document.getElementById('examPublishEndTime').value = '';
    const sel = document.getElementById('examPublishClassIds');
    loadExamClassSelect(courseId, sel);
    document.getElementById('examPublishModal').style.display = 'block';
}

function closeExamPublishModal() {
    document.getElementById('examPublishModal').style.display = 'none';
}

function confirmExamPublish() {
    const examId = Number(document.getElementById('examPublishExamId').value);
    const courseId = Number(document.getElementById('examPublishCourseId').value);
    const startTime = document.getElementById('examPublishStartTime').value;
    const endTime = document.getElementById('examPublishEndTime').value;
    const classIds = Array.from(document.getElementById('examPublishClassIds').selectedOptions)
        .map(o => Number(o.value));

    if (!startTime || !endTime) {
        alert('请选择开始和结束时间');
        return;
    }
    if (classIds.length === 0) {
        alert('请至少选择一个班级');
        return;
    }

    fetch('/teacher/course/exam/publish', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ examId, courseId, startTime, endTime, classIds })
    })
        .then(res => res.json())
        .then(data => {
            if (data.success) {
                alert(data.message || '发布成功');
                location.reload();
            } else {
                alert(data.message || '发布失败');
            }
        })
        .catch(err => {
            console.error(err);
            alert('请求失败');
        });
}

function openExamScheduleModal(examId, courseId, start, end) {
    document.getElementById('examScheduleExamId').value = examId;
    document.getElementById('examScheduleCourseId').value = courseId;
    document.getElementById('examScheduleStartTime').value = start || '';
    document.getElementById('examScheduleEndTime').value = end || '';
    const sel = document.getElementById('examScheduleClassIds');
    loadExamClassSelect(courseId, sel, () => {
        fetch(`/teacher/course/exam/class-binding?examId=${examId}`)
            .then(r => r.json())
            .then(ids => {
                if (!Array.isArray(ids)) return;
                Array.from(sel.options).forEach(opt => {
                    opt.selected = ids.map(String).includes(String(opt.value));
                });
            })
            .catch(() => {});
    });
    document.getElementById('examScheduleModal').style.display = 'block';
}

function closeExamScheduleModal() {
    document.getElementById('examScheduleModal').style.display = 'none';
}

function confirmExamScheduleUpdate() {
    const examId = Number(document.getElementById('examScheduleExamId').value);
    const courseId = Number(document.getElementById('examScheduleCourseId').value);
    const startTime = document.getElementById('examScheduleStartTime').value;
    const endTime = document.getElementById('examScheduleEndTime').value;
    const classIds = Array.from(document.getElementById('examScheduleClassIds').selectedOptions)
        .map(o => Number(o.value));

    if (!startTime || !endTime) {
        alert('请选择开始和结束时间');
        return;
    }
    if (classIds.length === 0) {
        alert('请至少选择一个班级');
        return;
    }

    fetch('/teacher/course/exam/update-schedule', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ examId, courseId, startTime, endTime, classIds })
    })
        .then(res => res.json())
        .then(data => {
            if (data.success) {
                alert(data.message || '已保存');
                location.reload();
            } else {
                alert(data.message || '保存失败');
            }
        })
        .catch(err => {
            console.error(err);
            alert('请求失败');
        });
}

function deleteExam(examId, courseId) {
    if (!confirm('确定要删除该考试吗？')) return;
    const form = document.createElement('form');
    form.method = 'POST';
    form.action = '/teacher/course/exam/delete';
    const i1 = document.createElement('input');
    i1.name = 'examId';
    i1.value = examId;
    const i2 = document.createElement('input');
    i2.name = 'courseId';
    i2.value = courseId;
    form.appendChild(i1);
    form.appendChild(i2);
    document.body.appendChild(form);
    form.submit();
}
