<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="vi">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>500 - Loi he thong</title>
<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="error-shell">
    <div>
        <div class="error-code">500</div>
        <p class="error-message">Da co loi xay ra o may chu. Vui long thu lai sau.</p>
        <a class="btn btn-primary" href="${pageContext.request.contextPath}/login">Ve trang dang nhap</a>
    </div>
</div>
</body></html>
