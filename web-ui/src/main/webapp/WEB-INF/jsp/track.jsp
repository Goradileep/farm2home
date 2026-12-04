<%@ page pageEncoding="UTF-8" %>
<%@ include file="common/header.jspf" %>

<section class="container section narrow">
    <h1 class="page-title">${title}</h1>
    <p class="muted">Orders placed with +91 ${userId}</p>

    <div id="orders"></div>

    <%-- Timeline step template, rendered on the server with JSTL and cloned by track.js --%>
    <template id="timelineTemplate">
        <ol class="timeline">
            <c:forEach var="step" items="${steps}" varStatus="s">
                <li data-step="${step}"><span class="dot">${s.count}</span><span class="label">${step.replace('_', ' ')}</span></li>
            </c:forEach>
        </ol>
    </template>
</section>

<%@ include file="common/footer.jspf" %>
<script src="${pageContext.request.contextPath}/js/track.js?v=${assetVersion}"></script>
</body>
</html>
