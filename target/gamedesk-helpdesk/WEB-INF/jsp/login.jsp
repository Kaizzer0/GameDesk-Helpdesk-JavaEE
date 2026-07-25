<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Dang nhap - GameDesk Helpdesk</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="auth-shell">
    <div class="auth-brand-panel">
        <div class="accent-bar"></div>
        <div class="wordmark">GameDesk Helpdesk</div>
        <p>He thong ho tro ky thuat tap trung cho nguoi choi: tao ticket, theo doi tien trinh xu ly va nhan phan hoi tu doi ngu ho tro.</p>
    </div>
    <div class="auth-form-panel">
        <div class="auth-form-card">
            <h1>Dang nhap</h1>
            <p class="auth-subtitle">Nhap thong tin tai khoan de tiep tuc</p>

            <div id="loginError" class="alert alert-danger d-none"></div>

            <div class="mb-3">
                <label class="form-label">Email</label>
                <input type="email" id="email" class="form-control" placeholder="ban@garena.vn">
            </div>
            <div class="mb-3">
                <label class="form-label">Mat khau</label>
                <input type="password" id="password" class="form-control">
            </div>
            <button class="btn btn-primary w-100" onclick="doLogin()">Dang nhap</button>

            <div class="auth-links">
                <a href="${pageContext.request.contextPath}/register">Dang ky tai khoan</a> &middot;
                <a href="${pageContext.request.contextPath}/forgot-password">Quen mat khau?</a>
            </div>

            <hr class="auth-divider">
            <div class="auth-demo-box">
                Tai khoan demo (xem docs/04)<br>
                admin@garena-helpdesk.vn / Admin@123<br>
                staff@garena-helpdesk.vn / Staff@123<br>
                user@garena-helpdesk.vn / User@123
            </div>
        </div>
    </div>
</div>

<script>
function doLogin() {
    const email = document.getElementById('email').value;
    const password = document.getElementById('password').value;
    fetch('${pageContext.request.contextPath}/api/auth/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ email, password })
    })
    .then(r => r.json())
    .then(res => {
        if (!res.success) {
            const box = document.getElementById('loginError');
            box.textContent = res.message;
            box.classList.remove('d-none');
            return;
        }
        const role = res.data.role;
        if (role === 'ADMIN') window.location.href = '${pageContext.request.contextPath}/admin-dashboard';
        else if (role === 'STAFF') window.location.href = '${pageContext.request.contextPath}/staff-queue';
        else window.location.href = '${pageContext.request.contextPath}/user-dashboard';
    });
}
</script>
</body>
</html>
