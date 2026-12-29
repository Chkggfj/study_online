// 学生端课程详情页 JS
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
// 加载未读通知数量
function loadUnreadNoticeCount() {
    fetch('/student/notice/unread-count?_=' + Date.now())
        .then(res => res.json())
        .then(data => {
            const unreadCount = data.count || 0;
            const noticeMenuItem = document.querySelector('.menu a[data-tab="notice"]');
            if (!noticeMenuItem) return;

            const existingBadge = noticeMenuItem.querySelector('.unread-badge');
            if (existingBadge) existingBadge.remove();

            if (unreadCount > 0) {
                const badge = document.createElement('span');
                badge.className = 'unread-badge';
                badge.textContent = unreadCount;
                noticeMenuItem.appendChild(badge);
            }
        })
        .catch(err => console.error('加载未读通知数量失败', err));
}

document.addEventListener('DOMContentLoaded', function() {
    // 获取 courseId（由页面内嵌脚本定义）
    if (typeof courseId === 'undefined') {
        console.error('courseId 未定义');
        return;
    }
    loadHomeworkList();
    loadExamList();
    loadResourceList();
    loadNoticeList();
    loadUnreadNoticeCount();

    // 绑定 Tab 切换
    const tabs = document.querySelectorAll('.menu a[data-tab]');
    tabs.forEach(tab => {
        tab.addEventListener('click', function(e) {
            e.preventDefault();
            const target = this.getAttribute('data-tab');
            // 切换菜单激活样式
            tabs.forEach(t => t.classList.remove('active'));
            this.classList.add('active');
            // 切换内容显示
            document.querySelectorAll('.tab-content').forEach(content => content.classList.remove('active'));
            const tabContent = document.getElementById(target + '-tab');
            if (tabContent) {
                tabContent.classList.add('active');
            }
            // 可选：重新加载数据（如果数据可能变化）
            if (target === 'homework') loadHomeworkList();
            else if (target === 'exam') loadExamList();
            else if (target === 'resource') loadResourceList();
            else if (target === 'notice') loadNoticeList();
        });
    });
});

// 从详情页返回时刷新未读数（pageshow + visibilitychange 双保险）
window.addEventListener('pageshow', function() {
    loadUnreadNoticeCount();
    const noticeTab = document.getElementById('notice-tab');
    if (noticeTab && noticeTab.classList.contains('active')) {
        loadNoticeList();
    }
});
document.addEventListener('visibilitychange', function() {
    if (!document.hidden) {
        loadUnreadNoticeCount();
        const noticeTab = document.getElementById('notice-tab');
        if (noticeTab && noticeTab.classList.contains('active')) {
            loadNoticeList();
        }
    }
});

// 加载作业列表
function loadHomeworkList() {
    fetch(`/student/course/${courseId}/homeworks`)
        .then(res => res.json())
        .then(data => {
            const container = document.getElementById('homework-list');
            if (!data || data.length === 0) {
                container.innerHTML = '<div class="empty-tip">暂无作业</div>';
                return;
            }
            let html = '';
            data.forEach(hw => {
                let statusClass = '', statusText = '';
                if (hw.submitted) {
                    statusClass = 'status-submitted';
                    statusText = '已完成';
                } else if (hw.status === 'PUBLISHED') {
                    statusClass = 'status-published';
                    statusText = '进行中';
                } else if (hw.status === 'DRAFT') {
                    statusClass = 'status-draft';
                    statusText = '未发布';
                } else {
                    statusClass = 'status-closed';
                    statusText = '已截止';
                }
                html += `
                    <div class="homework-item" onclick="location.href='/student/homework/detail/${hw.id}'">
                        <div class="homework-title">${escapeHtml(hw.title)}</div>
                        <div class="homework-time">截止时间：${formatDateTime(hw.deadline) || '无'}</div>
                        <span class="status ${statusClass}">${statusText}</span>
                    </div>
                `;
            });
            container.innerHTML = html;
        })
        .catch(err => {
            console.error(err);
            document.getElementById('homework-list').innerHTML = '<div class="empty-tip">加载失败</div>';
        });
}

// 加载考试列表
function loadExamList() {
    fetch(`/student/course/${courseId}/exams`)
        .then(res => res.json())
        .then(data => {
            const container = document.getElementById('exam-list');
            if (!data || data.length === 0) {
                container.innerHTML = '<div class="empty-tip">暂无考试</div>';
                return;
            }
            let html = '';
            data.forEach(exam => {
                let statusClass = '', statusText = '';
                if (exam.submitted) {
                    statusClass = 'status-submitted';
                    statusText = '已完成';
                } else {
                    // 根据后端返回的状态设置样式（假设可能为 '未开始'、'进行中'、'已结束'）
                    if (exam.status === '未开始') statusClass = 'status-draft';
                    else if (exam.status === '进行中') statusClass = 'status-published';
                    else if (exam.status === '已结束') statusClass = 'status-closed';
                    else statusClass = 'status-draft';
                    statusText = exam.status;
                }
                html += `
                    <div class="exam-item" data-exam-id="${exam.id}" data-status="${exam.status}" data-submitted="${exam.submitted}">
                        <div class="exam-title">${escapeHtml(exam.title)}</div>
                        <div class="exam-time">考试时间：${formatDateTime(exam.startTime) || ''} ~ ${formatDateTime(exam.endTime) || ''}</div>
                        <span class="status ${statusClass}">${statusText}</span>
                    </div>
                `;
            });
            container.innerHTML = html;

            // 绑定点击事件
            document.querySelectorAll('.exam-item').forEach(item => {
                item.addEventListener('click', () => {
                    const examId = item.getAttribute('data-exam-id');
                    const status = (item.getAttribute('data-status') || '').toLowerCase();
                    const submitted = item.getAttribute('data-submitted') === 'true';

                    // 未开始
                    if (status.includes('未开始') || status === 'not_started') {
                        showMessage('考试未开始，请耐心等待', 'info');
                        return;
                    }

                    // 进行中或已结束，允许进入考试页面查看
                    if (status.includes('进行中') || status === 'in_progress' || status.includes('已结束') || status === 'ended' || submitted) {
                        window.location.href = `/student/exam/view/${examId}`;
                        return;
                    }

                    // 其他未知状态
                    showMessage('考试状态异常，无法进入', 'error');
                });
            });
        })
        .catch(err => console.error(err));
}

// 加载资源列表
function loadResourceList() {
    fetch(`/student/course/${courseId}/resources`)
        .then(res => res.json())
        .then(data => {
            const container = document.getElementById('resource-list');
            if (!data || data.length === 0) {
                container.innerHTML = '<div class="empty-tip">暂无资源</div>';
                return;
            }
            let html = '';
            data.forEach(res => {
                const fileUrl = res.url || '';
                html += `
                    <div class="resource-item">
                        <div class="resource-info">
                            <div class="resource-filename">${escapeHtml(res.filename)}</div>
                            <div class="resource-meta">${res.size || '未知大小'} | ${formatDateTime(res.uploadTime) || ''}</div>
                        </div>
                        ${fileUrl ? `<a href="${escapeHtml(fileUrl)}" target="_blank" class="resource-download">下载</a>` : '<span class="resource-download disabled">无文件</span>'}
                    </div>
                `;
            });
            container.innerHTML = html;
        })
        .catch(err => {
            document.getElementById('resource-list').innerHTML = '<div class="empty-tip">加载失败</div>';
            console.error(err);
        });
}

// 加载通知列表
function loadNoticeList() {
    fetch(`/student/course/${courseId}/notices`)
        .then(res => res.json())
        .then(data => {
            const container = document.getElementById('notice-list');
            if (!data || data.length === 0) {
                container.innerHTML = '<div class="empty-tip">暂无通知</div>';
                return;
            }
            let html = '';
            data.forEach(notice => {
                html += `
                    <div class="notice-item" onclick="location.href='/student/notice/detail/${notice.id}'">
                        <div class="notice-title">${escapeHtml(notice.title)}</div>
                        <div class="notice-time">发布时间：${formatDateTime(notice.publishTime) || ''}</div>
                        ${!notice.isRead ? '<span class="status status-unread">未读</span>' : ''}
                    </div>
                `;
            });
            container.innerHTML = html;
        })
        .catch(err => {
            document.getElementById('notice-list').innerHTML = '<div class="empty-tip">加载失败</div>';
            console.error(err);
        });
}


