<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Sign in - Oracle</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/app.css">
</head>
<body class="auth-page">
<header class="site-header">
    <a class="brand" href="${pageContext.request.contextPath}/"><span class="brand-mark">卜</span><span>ORACLE</span></a>
    <span class="step-label">Return · 00</span>
</header>
<main class="auth-main auth-main-compact">
    <section class="auth-visual">
        <img src="${pageContext.request.contextPath}/assets/moon-mosaic.jpg" alt="Detailed mosaic of the Moon">
        <blockquote>“The same sky.<br>A new question.”</blockquote>
    </section>
    <section class="form-region">
        <div class="form-heading">
            <p class="section-number">Welcome back</p>
            <h1>Return to your chart.</h1>
            <p>Your BaZi profile is ready for today’s reading.</p>
        </div>
        <c:if test="${not empty error}"><div class="alert" role="alert"><c:out value="${error}"/></div></c:if>
        <form method="post" action="${pageContext.request.contextPath}/login" class="stack-form">
            <input type="hidden" name="csrfToken" value="${csrfToken}">
            <label class="field"><span>Username</span><input name="username" value="<c:out value='${username}'/>" autocomplete="username" required autofocus></label>
            <label class="field"><span>Password</span><input type="password" name="password" autocomplete="current-password" required></label>
            <button class="button button-wide" type="submit">Sign in</button>
        </form>
        <p class="form-switch">New to Oracle? <a href="${pageContext.request.contextPath}/register">Create a profile</a></p>
    </section>
</main>
</body>
</html>
