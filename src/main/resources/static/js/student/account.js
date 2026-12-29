// 打开修改头像弹窗
function openAvatarModal() {
    document.getElementById('avatarModal').style.display = 'flex';
}

// 打开修改密码弹窗
function openPasswordModal() {
    document.getElementById('passwordModal').style.display = 'flex';
}

// 关闭指定弹窗
function closeModal(id) {
    document.getElementById(id).style.display = 'none';
}

// 密码强度校验（字母+数字+特殊字符，至少6位）
function checkPassword() {
    const newPassword = document.getElementById('newPassword').value;
    const pattern = /^(?=.*[A-Za-z])(?=.*\d)(?=.*[!@#$%^&*()_+\-=[\]{};':"\\|,.<>/?]).{6,}$/;
    if (!pattern.test(newPassword)) {
        alert("新密码必须包含字母、数字和特殊字符，且至少6位");
        return false;
    }
    return true;
}

// 自动隐藏提示信息（3秒后消失）
setTimeout(() => {
    const alerts = document.querySelectorAll('.alert');
    alerts.forEach(alert => {
        alert.style.display = 'none';
    });
}, 3000);