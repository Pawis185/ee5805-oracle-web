<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Today’s reading - Oracle</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/app.css">
    <script defer src="${pageContext.request.contextPath}/assets/app.js"></script>
</head>
<body class="app-page">
<header class="app-header">
    <a class="brand" href="${pageContext.request.contextPath}/app/dashboard"><span class="brand-mark">卜</span><span>ORACLE</span></a>
    <div class="user-actions"><span><c:out value="${user.username}"/></span><form method="post" action="${pageContext.request.contextPath}/logout"><input type="hidden" name="csrfToken" value="${csrfToken}"><button class="text-button" type="submit">Sign out</button></form></div>
</header>
<main class="app-main">
    <section class="profile-rail">
        <div><span class="rail-label">YOUR FOUR PILLARS</span><strong class="bazi"><c:out value="${user.bazi}"/></strong></div>
        <div class="profile-facts"><p><span>Birthplace</span><c:out value="${user.birthPlace}"/></p><p><span>Beijing time</span><c:out value="${user.beijingDateTime}"/></p></div>
    </section>
    <section class="reading-layout">
        <div class="reading-intro">
            <p class="section-number">02 / Today’s question</p>
            <h1>Where should the oracle look?</h1>
            <p>Choose one or more parts of life. Today’s date and your BaZi always lead to the same poem.</p>
            <img src="${pageContext.request.contextPath}/assets/moon-mosaic.jpg" alt="Moon mosaic detail">
        </div>
        <div class="reading-form-region">
            <c:if test="${not empty error}"><div class="alert" role="alert"><c:out value="${error}"/></div></c:if>
            <form method="post" action="${pageContext.request.contextPath}/app/fortune" data-loading-form>
                <input type="hidden" name="csrfToken" value="${csrfToken}">
                <fieldset class="choice-fieldset"><legend>Areas of interest</legend><div class="choice-grid">
                    <label><input type="checkbox" name="interests" value="romance"><span>Romance<small>情缘</small></span></label>
                    <label><input type="checkbox" name="interests" value="career"><span>Career<small>事业</small></span></label>
                    <label><input type="checkbox" name="interests" value="money"><span>Money<small>财运</small></span></label>
                    <label><input type="checkbox" name="interests" value="health"><span>Health<small>身心</small></span></label>
                    <label><input type="checkbox" name="interests" value="family"><span>Family<small>家宅</small></span></label>
                </div></fieldset>
                <fieldset class="language-fieldset"><legend>Reading language</legend><div class="segmented">
                    <label><input type="radio" name="language" value="zh" checked><span>中文</span></label>
                    <label><input type="radio" name="language" value="en"><span>English</span></label>
                    <label><input type="radio" name="language" value="ja"><span>日本語</span></label>
                </div></fieldset>
                <button class="button button-wide" type="submit" data-loading-label="Consulting the oracle…">Reveal today’s poem</button>
                <p class="form-note">Interpretations are generated live by Azure GPT-4o.</p>
            </form>
        </div>
    </section>
</main>
</body>
</html>
