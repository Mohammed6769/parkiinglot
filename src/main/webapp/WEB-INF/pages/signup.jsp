<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<t:pageTemplate pageTitle="Sign Up">
    <h1>Sign Up</h1>
    <c:if test="${message != null}">
        <div class="alert alert-warning" role="alert">
                ${fn:escapeXml(message)}
        </div>
    </c:if>
    <form class="needs-validation" novalidate method="POST" action="${pageContext.request.contextPath}/SignUp">
        <div class="row">
            <div class="col-md-6 mb-3">
                <label for="username">Username</label>
                <input type="text" class="form-control" id="username" name="username" minlength="3" maxlength="100"
                       value="${fn:escapeXml(username)}" required>
                <div class="invalid-feedback">
                    Username is required.
                </div>
            </div>
        </div>
        <div class="row">
            <div class="col-md-6 mb-3">
                <label for="email">Email</label>
                <input type="email" class="form-control" id="email" name="email" maxlength="100"
                       value="${fn:escapeXml(email)}" required>
                <div class="invalid-feedback">
                    A valid email is required.
                </div>
            </div>
        </div>
        <div class="row">
            <div class="col-md-6 mb-3">
                <label for="password">Password</label>
                <input type="password" class="form-control" id="password" name="password" minlength="6" required>
                <div class="invalid-feedback">
                    The password must have at least 6 characters.
                </div>
            </div>
        </div>
        <div class="row">
            <div class="col-md-6 mb-3">
                <label for="confirm_password">Confirm password</label>
                <input type="password" class="form-control" id="confirm_password" name="confirm_password" minlength="6" required>
                <div class="invalid-feedback">
                    Please confirm the password.
                </div>
            </div>
        </div>
        <hr class="mb-4">
        <button class="btn btn-primary btn-lg" type="submit">Sign Up</button>
        <p class="mt-3">Already have an account? <a href="${pageContext.request.contextPath}/Login">Sign in</a></p>
    </form>
</t:pageTemplate>
