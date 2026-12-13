<%-- Home page: shows values the controller put into the Model. Author: sandeeprsuthar --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ include file="header.jspf" %>
<h1>Welcome to the ${drive}</h1>
<p>Today is ${today}. Registration closes on 20 December 2026.</p>
<p>You have opened this page <strong>${visits}</strong> time(s) in this session.</p>
<form action="${pageContext.request.contextPath}/students/search" method="get" class="card">
    <h3>Quick search (@RequestParam)</h3>
    Branch <select name="branch"><option>ALL</option><option>IT</option><option>CE</option></select>
    Min CGPA <input name="minCgpa" value="8" size="4">
    <button>Search</button>
</form>
</main></body></html>
