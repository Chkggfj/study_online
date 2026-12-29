function loadHomework() {
    // 隐藏课程部分，显示作业部分
    document.getElementById('courses-section').style.display = 'none';
    document.getElementById('homework-section').style.display = 'block';

    // 通过AJAX加载作业数据
    fetch('/teacher/homework')
        .then(response => response.json())
        .then(data => {
            const homeworkList = document.getElementById('homework-list');
            homeworkList.innerHTML = '';

            if (data.length === 0) {
                homeworkList.innerHTML = '<p>暂无作业</p>';
                return;
            }

            data.forEach(homework => {
                const homeworkItem = document.createElement('div');
                homeworkItem.className = 'homework-item';
                homeworkItem.style.cssText = 'background: #fff; padding: 15px; margin-bottom: 10px; border-radius: 4px; box-shadow: 0 2px 4px rgba(0,0,0,0.1);';
                homeworkItem.innerHTML = `
                    <h3 style="margin: 0 0 10px 0;">${homework.title}</h3>
                    <p style="margin: 0; color: #666;">${homework.description}</p>
                `;
                homeworkList.appendChild(homeworkItem);
            });
        })
        .catch(error => {
            console.error('加载作业数据失败:', error);
            document.getElementById('homework-list').innerHTML = '<p>加载失败，请重试</p>';
        });
}

