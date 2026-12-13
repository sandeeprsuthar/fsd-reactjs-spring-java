<%-- Details page for /students/{id} (@PathVariable). Author: sandeeprsuthar --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ include file="header.jspf" %>
<h1>${student.name}</h1>
<div class="card">
    <p>Id: ${student.id} | Email: ${student.email} | Gender: ${student.gender}</p>
    <p>Branch: ${student.branch} | CGPA: ${student.cgpa}
        <c:if test="${student.cgpa >= 8}"><span class="badge">Dream company eligible</span></c:if></p>
    <p>Skills: <c:forEach var="k" items="${student.skills}" varStatus="st">${k}<c:if test="${!st.last}">, </c:if></c:forEach></p>
    <p>Willing to relocate: ${student.willingToRelocate ? 'Yes' : 'No'} | Preferred city: ${student.preferredCity}</p>
    <form method="post" action="${pageContext.request.contextPath}/students/${student.id}/shortlist"><button>Add to my shortlist</button></form>
</div>
</main></body></html>
