<%@ page contentType="text/html;charset=UTF-8" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Oracle - AI Fortune Reading</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/app.css">
</head>
<body class="landing-page">
<header class="site-header">
    <a class="brand" href="${pageContext.request.contextPath}/" aria-label="Oracle home">
        <span class="brand-mark">卜</span>
        <span>ORACLE</span>
    </a>
    <nav class="header-actions" aria-label="Account">
        <a class="text-link" href="${pageContext.request.contextPath}/login">Sign in</a>
        <a class="button button-small" href="${pageContext.request.contextPath}/register">Begin</a>
    </nav>
</header>

<main class="landing-main">
    <section class="landing-copy">
        <h1>Read the pattern.<br><span>Shape what comes next.</span></h1>
        <p>Birth time, BaZi, and one of ninety-six classical poems become a personal reading in your language.</p>
        <div class="landing-actions">
            <a class="button" href="${pageContext.request.contextPath}/register">Create your reading</a>
            <a class="quiet-link" href="${pageContext.request.contextPath}/login">I already have an account</a>
        </div>
        <p class="disclaimer">For cultural education and entertainment.</p>
    </section>
    <section class="moon-stage" aria-label="Lunar oracle visual">
        <img src="${pageContext.request.contextPath}/assets/moon-mosaic.jpg" alt="Detailed mosaic of the Moon">
        <div class="moon-caption">
            <span>四柱</span>
            <strong>YEAR · MONTH · DAY · HOUR</strong>
        </div>
    </section>
</main>
</body>
</html>
