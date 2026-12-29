// teacher/homework.js - 教师端作业管理功能（完整版）

// teacher/homework.js - 教师端作业管理功能（修正版）

document.addEventListener('DOMContentLoaded', function() {
    const container = document.querySelector('.homework-list-wrapper');
    if (!container) return;

    container.addEventListener('click', function(e) {
        // 检查是否点击的是homework-item本身（而不是按钮）
        const homeworkItem = e.target.closest('.homework-item');
        if (homeworkItem && !e.target.closest('button')) {
            const homeworkId = homeworkItem.getAttribute('data-id');
            if (homeworkId) {
                window.location.href = `/teacher/course/homework/detail-page/${homeworkId}`;
            }
            return;
        }

        // 发布按钮
        const publishBtn = e.target.closest('.publish-btn');
        if (publishBtn) {
            e.stopPropagation();
            const homeworkId = publishBtn.getAttribute('data-id');
            const courseId = publishBtn.getAttribute('data-course');
            if (homeworkId && courseId) {
                openPublishModal(homeworkId, courseId);
            }
            return;
        }

        // 编辑按钮
        const editBtn = e.target.closest('.edit-btn');
        if (editBtn) {
            e.preventDefault();
            e.stopPropagation();
            const homeworkId = editBtn.getAttribute('data-id');
            const status = editBtn.getAttribute('data-status');
            console.log('编辑按钮被点击, homeworkId:', homeworkId, 'status:', status); // 调试
            if (status === 'PUBLISHED') {
                openDeadlineModal(homeworkId);
            } else {
                window.location.href = `/teacher/course/homework/edit?homeworkId=${homeworkId}`;
            }
            return;
        }

        // 删除按钮
        const deleteBtn = e.target.closest('.delete-btn');
        if (deleteBtn) {
            e.stopPropagation();
            const homeworkId = deleteBtn.getAttribute('data-id');
            const courseId = deleteBtn.getAttribute('data-course');
            if (homeworkId && courseId) {
                deleteHomework(homeworkId, courseId);
            }
            return;
        }
    });
});

// ========== 发布作业相关 ==========
function openPublishModal(homeworkId, courseId) {
    document.getElementById("publishHomeworkId").value = homeworkId;
    let courseIdInput = document.getElementById("publishCourseId");
    if (!courseIdInput) {
        courseIdInput = document.createElement("input");
        courseIdInput.type = "hidden";
        courseIdInput.id = "publishCourseId";
        document.body.appendChild(courseIdInput);
    }
    courseIdInput.value = courseId;
    document.getElementById("deadline").value = "";

    fetch(`/teacher/course/homework/classList?courseId=${courseId}`)
        .then(res => res.json())
        .then(data => {
            let select = document.getElementById("classIds");
            select.innerHTML = '<option disabled selected>请选择班级</option>';
            data.forEach(c => {
                let option = document.createElement("option");
                option.value = c.id;
                option.text = c.className;
                select.appendChild(option);
            });
        })
        .catch(err => console.error("加载班级列表失败", err));

    document.getElementById("publishModal").style.display = "block";
}

function closeModal() {
    document.getElementById("publishModal").style.display = "none";
}

function confirmPublish() {
    const homeworkId = Number(document.getElementById("publishHomeworkId").value);
    const deadline = document.getElementById("deadline").value;
    const classIds = Array.from(document.getElementById("classIds").selectedOptions)
                          .map(o => o.value);

    if (!homeworkId) { alert("作业ID不能为空！"); return; }
    if (!deadline) { alert("请选择截止时间！"); return; }
    if (classIds.length === 0) { alert("请选择至少一个班级！"); return; }

    fetch('/teacher/course/homework/publish', {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify({homeworkId, deadline, classIds})
    })
    .then(response => {
        if (!response.ok) throw new Error("发布请求失败");
        return response.text();
    })
    .then(data => {
        if (data === 'ok') {
            alert("发布成功");
            location.reload();
        } else {
            alert("发布失败：" + data);
        }
    })
    .catch(err => {
        console.error("发布错误:", err);
        alert("请求失败：" + err.message);
    });
}

// ========== 删除作业 ==========
function deleteHomework(homeworkId, courseId) {
    if (confirm('确定要删除该作业吗？删除后不可恢复。')) {
        fetch(`/teacher/course/homework/delete?homeworkId=${homeworkId}`, {
            method: 'DELETE',
            headers: { 'Content-Type': 'application/json' }
        })
        .then(response => {
            if (response.ok) {
                location.reload();
            } else {
                alert('删除失败，请重试');
            }
        })
        .catch(error => {
            console.error('删除出错:', error);
            alert('删除出错，请检查网络');
        });
    }
}

// ========== 编辑作业和修改截止时间 ==========
let currentHomeworkId = null;

function openDeadlineModal(homeworkId) {
    currentHomeworkId = homeworkId;
    document.getElementById('deadlineModal').style.display = 'flex';
}

function closeDeadlineModal() {
    document.getElementById('deadlineModal').style.display = 'none';
}

function confirmUpdateDeadline() {
    const newDeadline = document.getElementById('newDeadline').value;
    if (!newDeadline) {
        alert('请选择截止时间');
        return;
    }
    fetch(`/teacher/course/homework/deadline?homeworkId=${currentHomeworkId}&deadline=${newDeadline}`, {
        method: 'PATCH',
        headers: { 'Content-Type': 'application/json' }
    })
    .then(response => {
        if (response.ok) {
            alert('截止时间修改成功');
            location.reload();
        } else {
            alert('修改失败，请重试');
        }
    })
    .catch(err => {
        console.error(err);
        alert('请求失败，请检查网络');
    });
}