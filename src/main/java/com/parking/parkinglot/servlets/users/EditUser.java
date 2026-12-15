package com.parking.parkinglot.servlets.users;

import com.parking.parkinglot.common.UserDto;
import com.parking.parkinglot.ejb.UsersBean;
import jakarta.annotation.security.DeclareRoles;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.HttpConstraint;
import jakarta.servlet.annotation.ServletSecurity;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@DeclareRoles({"WRITE_USERS"})
@ServletSecurity(value = @HttpConstraint(rolesAllowed = {"WRITE_USERS"}))
@WebServlet(name = "EditUser", value = "/EditUser")
public class EditUser extends HttpServlet {

    /** All the usergroups of the application, offered on the Add User and Edit User pages. */
    static final String[] USER_GROUPS = {"READ_CARS", "WRITE_CARS", "READ_USERS", "WRITE_USERS", "INVOICING"};

    @Inject
    UsersBean usersBean;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long userId = Long.parseLong(request.getParameter("id"));
        UserDto user = usersBean.findById(userId);
        if (user == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "User not found");
            return;
        }
        showForm(request, response, user.getId(), user.getUsername(), user.getEmail(),
                usersBean.findUserGroupsByUsername(user.getUsername()), null);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long userId = Long.parseLong(request.getParameter("user_id"));
        String username = trim(request.getParameter("username"));
        String email = trim(request.getParameter("email"));
        // empty password = keep the current one
        String password = request.getParameter("password");
        String[] userGroupsParam = request.getParameterValues("user_groups");
        List<String> userGroups = userGroupsParam == null ? List.of() : Arrays.asList(userGroupsParam);

        UserDto current = usersBean.findById(userId);
        if (current == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "User not found");
            return;
        }

        String error = null;
        if (username.length() < 3 || username.length() > 100) {
            error = "The username must have between 3 and 100 characters.";
        } else if (email.isEmpty() || email.length() > 100) {
            error = "A valid email (at most 100 characters) is required.";
        } else if (!username.equals(current.getUsername()) && usersBean.usernameExists(username)) {
            error = "This username is already taken.";
        } else if (!email.equals(current.getEmail()) && usersBean.emailExists(email)) {
            error = "Another account already uses this email.";
        }
        if (error != null) {
            showForm(request, response, userId, username, email, userGroups, error);
            return;
        }

        usersBean.updateUser(userId, username, email, password, userGroups);
        response.sendRedirect(request.getContextPath() + "/Users");
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response, Long userId, String username,
                          String email, List<String> selectedGroups, String message)
            throws ServletException, IOException {
        request.setAttribute("userId", userId);
        request.setAttribute("username", username);
        request.setAttribute("email", email);
        request.setAttribute("selectedGroups", selectedGroups);
        request.setAttribute("userGroups", USER_GROUPS);
        request.setAttribute("message", message);
        request.setAttribute("activePage", "Users");
        request.getRequestDispatcher("/WEB-INF/pages/users/editUser.jsp").forward(request, response);
    }

    private static String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
