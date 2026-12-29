// 页面初始化
function initPage() {
    loadStudentInfo();
    loadCourseList();
    loadUnreadNoticeCount();
    bindMenuEvents();
    showSection('courses');
}

document.addEventListener('DOMContentLoaded', initPage);
// 从详情页返回时刷新未读数（pageshow + visibilitychange 双保险）
window.addEventListener('pageshow', function() {
    loadUnreadNoticeCount();
    const noticeSection = document.getElementById('notice-section');
    if (noticeSection && noticeSection.style.display !== 'none') {
        loadNoticeList();
    }
});
document.addEventListener('visibilitychange', function() {
    if (!document.hidden) {
        loadUnreadNoticeCount();
        const noticeSection = document.getElementById('notice-section');
        if (noticeSection && noticeSection.style.display !== 'none') {
            loadNoticeList();
        }
    }
});

// 加载未读通知数量
function loadUnreadNoticeCount() {
    fetch('/student/notice/unread-count?_=' + Date.now())
        .then(res => res.json())
        .then(data => {
            const unreadCount = data.count || 0;
            const noticeMenuItem = document.querySelector('.menu a[data-section="notice"]');
            if (!noticeMenuItem) return;

            // 先移除旧标记
            const existingBadge = noticeMenuItem.querySelector('.unread-badge');
            if (existingBadge) existingBadge.remove();

            // 有未读时才添加新标记
            if (unreadCount > 0) {
                const badge = document.createElement('span');
                badge.className = 'unread-badge';
                badge.textContent = unreadCount;
                noticeMenuItem.appendChild(badge);
            }
        })
        .catch(err => console.error('加载未读通知数量失败', err));
}

// 获取学生信息（示例接口，请根据实际后端调整）
function loadStudentInfo() {
    fetch('/student/info')
        .then(res => res.json())
        .then(data => {
            console.log('学生信息数据:', data);
            if (data && Object.keys(data).length > 0) {
                const avatarEl = document.querySelector('.student-info .avatar');
                const nameEl = document.querySelector('.student-info .name');
                const accountEl = document.querySelector('.student-info .account');
                
                const avatarUrl = data.avatar && data.avatar.trim() !== '' 
                    ? data.avatar 
                    : '/images/default-avatar.jpeg';
                
                console.log('头像URL:', avatarUrl);
                avatarEl.src = avatarUrl;
                nameEl.textContent = data.name || '学生';
                accountEl.textContent = data.account || '';
            } else {
                console.error('学生信息为空');
            }
        })
        .catch(err => console.error('加载学生信息失败', err));
}

// 加载我的课程列表
function loadCourseList() {
    fetch('/student/courses')
        .then(res => res.json())
        .then(data => {
            const container = document.getElementById('course-list');
            if (!data || data.length === 0) {
                container.innerHTML = '<div class="empty-tip">暂无课程，请联系教师添加</div>';
                return;
            }
            let html = '';
            data.forEach(course => {
                html += `
                    <div class="course-card" onclick="location.href='/student/course/detail/${course.id}'">
                        <img src="${course.coverImage || '/images/course-default.jpg'}" alt="封面">
                        <div class="course-info">
                            <div class="course-name">${escapeHtml(course.name)}</div>
                            <div class="course-teacher">教师：${escapeHtml(course.teacher_name || '')}</div>
                            <div class="course-time">学期：${formatDateTime(course.start_time) || ''} ~ ${formatDateTime(course.end_time) || ''}</div>
                        </div>
                    </div>
                `;
            });
            container.innerHTML = html;
        })
        .catch(err => {
            document.getElementById('course-list').innerHTML = '<div class="empty-tip">加载失败，请稍后重试</div>';
            console.error(err);
        });
}

// 加载作业列表
function loadHomeworkList() {
    fetch('/student/homework/list')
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
            document.getElementById('homework-list').innerHTML = '<div class="empty-tip">加载失败</div>';
            console.error(err);
        });
}

// 加载考试列表
function loadExamList() {
    fetch('/student/exam/list')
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
                if (exam.status === '未开始') {
                    statusClass = 'status-draft';
                    statusText = '未开始';
                } else if (exam.status === '进行中') {
                    statusClass = 'status-published';
                    statusText = '进行中';
                } else {
                    statusClass = 'status-closed';
                    statusText = '已结束';
                }
                html += `
                    <div class="exam-item" onclick="location.href='/student/exam/view/${exam.id}'">
                        <div class="exam-title">${escapeHtml(exam.title)}</div>
                        <div class="exam-time">考试时间：${formatDateTime(exam.startTime) || '待定'} ~ ${formatDateTime(exam.endTime) || '待定'}</div>
                        <span class="status ${statusClass}">${statusText}</span>
                    </div>
                `;
            });
            container.innerHTML = html;
        })
        .catch(err => {
            document.getElementById('exam-list').innerHTML = '<div class="empty-tip">加载失败</div>';
            console.error(err);
        });
}
// 加载通知列表
function loadNoticeList() {
    fetch('/student/notice/list')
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
                        <div class="notice-meta">
                            <span class="notice-teacher">发布人：${escapeHtml(notice.teacherName || notice.teacherAccount)}</span>
                            <span class="notice-time">${formatDateTime(notice.createTime) || ''}</span>
                        </div>
                    </div>
                `;
            });
            container.innerHTML = html;
        })
        .catch(err => {
            console.error(err);
            document.getElementById('notice-list').innerHTML = '<div class="empty-tip">加载失败</div>';
        });
}

// 修改 showSection 函数
function showSection(section) {
    document.getElementById('courses-section').style.display = 'none';
    document.getElementById('homework-section').style.display = 'none';
    document.getElementById('exam-section').style.display = 'none';
    document.getElementById('notice-section').style.display = 'none'; // 新增
    if (section === 'courses') {
        document.getElementById('courses-section').style.display = 'block';
    } else if (section === 'homework') {
        document.getElementById('homework-section').style.display = 'block';
        loadHomeworkList();
    } else if (section === 'exam') {
        document.getElementById('exam-section').style.display = 'block';
        loadExamList();
    } else if (section === 'notice') { // 新增
        document.getElementById('notice-section').style.display = 'block';
        loadNoticeList();
    }
}


// 绑定菜单点击事件
function bindMenuEvents() {
    const menuItems = document.querySelectorAll('.menu a[data-section]');
    menuItems.forEach(item => {
        item.addEventListener('click', function(e) {
            e.preventDefault();
            const section = this.getAttribute('data-section');
            showSection(section);
        });
    });
}

// 简单的防XSS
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
        // 检查日期是否有效
        if (isNaN(date.getTime())) {
            return dateTimeStr; // 或者返回 ''
        }
        // 如果原字符串只包含日期（无时间部分），则只输出日期
        if (dateTimeStr.length === 10 && dateTimeStr.includes('-')) {
            return date.toLocaleDateString('zh-CN');
        }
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