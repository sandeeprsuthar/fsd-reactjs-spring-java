<%-- Lab 9: registration form using the Spring form tag library, bound to the "student" model attribute.
     path="name" both FILLS the input from student.getName() and BINDS it back with setName() on submit.
     Author: sandeeprsuthar --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ include file="header.jspf" %>
<h1>Register for the placement drive</h1>
<form:form modelAttribute="student" method="post" cssClass="card">
    <form:errors path="*" cssClass="error" element="div"/>
    <label>Full name</label> <form:input path="name"/>
    <label>Email</label> <form:input path="email" type="email"/>
    <label>Branch</label> <form:select path="branch" items="${branches}"/>
    <label>CGPA</label> <form:input path="cgpa"/> <form:errors path="cgpa" cssClass="error"/>
    <label>Gender</label> <form:radiobutton path="gender" value="Male"/> Male <form:radiobutton path="gender" value="Female"/> Female
    <label>Skills</label> <form:checkboxes path="skills" items="${allSkills}"/>
    <label>Preferred city</label> <form:select path="preferredCity"><form:option value="" label="-- any --"/><form:options items="${cities}"/></form:select>
    <label><form:checkbox path="willingToRelocate"/> Willing to relocate</label>
    <button type="submit">Register</button>
</form:form>
</main></body></html>
