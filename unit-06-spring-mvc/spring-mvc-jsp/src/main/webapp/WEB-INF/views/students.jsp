<%-- List page: JSTL c:forEach over the "students" model attribute. Author: sandeeprsuthar --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ include file="header.jspf" %>
<h1>${title}</h1>
<c:choose>
    <c:when test="${empty students}"><p>No students found.</p></c:when>
    <c:otherwise>
        <table>
            <tr><th>Id</th><th>Name</th><th>Branch</th><th>CGPA</th><th>Skills</th><th></th></tr>
            <c:forEach var="s" items="${students}">
                <tr>
                    <td>${s.id}</td><td>${s.name}</td><td>${s.branch}</td>
                    <td><fmt:formatNumber value="${s.cgpa}" minFractionDigits="2" maxFractionDigits="2"/></td>
                    <td>${s.skills}</td>
                    <td><a href="${pageContext.request.contextPath}/students/${s.id}">View</a></td>
                </tr>
            </c:forEach>
        </table>
        <p>${students.size()} student(s)</p>
    </c:otherwise>
</c:choose>
</main></body></html>
