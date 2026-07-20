<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Reading ${result.fortune.index} - Oracle</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/app.css">
</head>
<body class="app-page result-page">
<header class="app-header">
    <a class="brand" href="${pageContext.request.contextPath}/app/dashboard"><span class="brand-mark">卜</span><span>ORACLE</span></a>
    <a class="text-link" href="${pageContext.request.contextPath}/app/dashboard">New question</a>
</header>
<main class="result-main">
    <section class="poem-panel">
        <div class="fortune-index">${result.fortune.index}<span>/ 96</span></div>
        <p class="fortune-category fortune-${result.fortune.category}"><c:out value="${result.fortune.category}"/> fortune</p>
        <blockquote><c:out value="${result.fortune.poem}"/></blockquote>
        <div class="result-meta"><span><c:out value="${result.interests}"/></span><span><c:out value="${user.bazi}"/></span></div>
    </section>
    <section class="interpretation-panel">
        <p class="section-number">03 / Interpretation</p>
        <h1>Your reading</h1>
        <div class="interpretation"><c:out value="${result.interpretation}"/></div>
        <div class="result-actions"><a class="button" href="${pageContext.request.contextPath}/app/dashboard">Ask another question</a><p>Saved to your reading history.</p></div>
    </section>
</main>
</body>
</html>
