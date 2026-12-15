<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<t:pageTemplate pageTitle="Edit User">
    <h1>Edit User</h1>
    <c:if test="${message != null}">
        <div class="alert alert-warning" role="alert">
                ${fn:escapeXml(message)}
        </div>
    </c:if>
    <form class="needs-validation" novalidate method="POST" action="${pageContext.request.contextPath}/EditUser">
        <div class="row">
            <div class="col-md-6 mb-3">
                <label for="username">Username</label>
                <input type="text" class="form-control" id="username" name="username"
                       value="${fn:escapeXml(username)}" minlength="3" maxlength="100" required>
                <div class="invalid-feedback">
                    Username is required (3-100 characters).
                </div>
            </div>
        </div>
        <div class="row">
            <div class="col-md-6 mb-3">
                <label for="email">Email</label>
                <input type="email" class="form-control" id="email" name="email"
                       value="${fn:escapeXml(email)}" maxlength="100" required>
                <div class="invalid-feedback">
                    A valid email is required.
                </div>
            </div>
        </div>
        <div class="row">
            <div class="col-md-6 mb-3">
                <label for="password">Password</label>
                <input type="password" class="form-control" id="password" name="password" value=""
                       autocomplete="new-password">
                <small class="text-body-secondary">Leave empty to keep the current password.</small>
            </div>
        </div>
        <div class="row">
            <div class="col-md-6 mb-3">
                <label for="user_groups">Groups</label>
                <select class="form-select" id="user_groups" name="user_groups" multiple>
                    <c:forEach var="user_group" items="${userGroups}">
                        <option value="${user_group}" ${selectedGroups.contains(user_group) ? 'selected' : ''}>${user_group}</option>
                    </c:forEach>
                </select>
            </div>
        </div>
        <input type="hidden" name="user_id" value="${userId}" />
        <hr class="mb-4">
        <button class="btn btn-primary btn-lg" type="submit">Save</button>
    </form>
</t:pageTemplate>
