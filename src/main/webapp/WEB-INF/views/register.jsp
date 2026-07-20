<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Create profile - Oracle</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/app.css">
    <script defer src="${pageContext.request.contextPath}/assets/app.js"></script>
</head>
<body class="auth-page">
<header class="site-header">
    <a class="brand" href="${pageContext.request.contextPath}/"><span class="brand-mark">卜</span><span>ORACLE</span></a>
    <span class="step-label">Profile · 01</span>
</header>
<main class="auth-main">
    <section class="auth-visual">
        <img src="${pageContext.request.contextPath}/assets/moon-mosaic.jpg" alt="Detailed mosaic of the Moon">
        <blockquote>“Gather the facts.<br>Interpret the pattern.”</blockquote>
    </section>
    <section class="form-region">
        <div class="form-heading">
            <p class="section-number">01 / Birth profile</p>
            <h1>Begin with the moment you arrived.</h1>
            <p>We convert your local birth time to Beijing time before calculating the Four Pillars.</p>
        </div>
        <c:if test="${not empty error}"><div class="alert" role="alert"><c:out value="${error}"/></div></c:if>
        <form method="post" action="${pageContext.request.contextPath}/register" class="stack-form" data-loading-form>
            <input type="hidden" name="csrfToken" value="${csrfToken}">
            <div class="field-row">
                <label class="field"><span>Username</span><input name="username" value="<c:out value='${username}'/>" pattern="[A-Za-z0-9_]{3,32}" maxlength="32" autocomplete="username" required></label>
                <label class="field"><span>Password</span><input type="password" name="password" minlength="8" maxlength="72" autocomplete="new-password" required></label>
            </div>
            <label class="field"><span>Birthplace</span><input name="birthPlace" value="<c:out value='${birthPlace}'/>" maxlength="120" placeholder="Singapore, Singapore" autocomplete="off" required><small>City and country, so historical time zones can be resolved.</small></label>
            <label class="field"><span>Local date and precise time of birth</span><input type="datetime-local" name="birthDateTime" value="<c:out value='${birthDateTime}'/>" required data-birth-date></label>
            <button class="button button-wide" type="submit" data-loading-label="Calculating BaZi…">Calculate my BaZi</button>
        </form>
        <p class="form-switch">Already registered? <a href="${pageContext.request.contextPath}/login">Sign in</a></p>
    </section>
</main>
</body>
</html>
