package com.parking.parkinglot.servlets;

import com.parking.parkinglot.ejb.UsersBean;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * Public self-registration page. Anyone can create an account here; new accounts only get
 * the READ_CARS usergroup. Extra rights (WRITE_CARS, READ_USERS, WRITE_USERS) must be given
 * by an administrator through the AddUser page or directly in the usergroups table.
 */
@WebServlet(name = "SignUp", value = "/SignUp")
public class SignUp extends HttpServlet {

    private static final List<String> DEFAULT_GROUPS = List.of("READ_CARS");
    private static final int MIN_PASSWORD_LENGTH = 6;

    @Inject
    UsersBean usersBean;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/pages/signup.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = trim(request.getParameter("username"));
        String email = trim(request.getParameter("email"));
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirm_password");

        String error = null;
        if (username.isEmpty() || email.isEmpty() || password == null || password.isEmpty()) {
            error = "All fields are required.";
        } else if (username.length() < 3 || username.length() > 100 || email.length() > 100) {
            error = "The username must have between 3 and 100 characters and the email at most 100.";
        } else if (password.length() < MIN_PASSWORD_LENGTH) {
            error = "The password must have at least " + MIN_PASSWORD_LENGTH + " characters.";
        } else if (!password.equals(confirmPassword)) {
            error = "The passwords do not match.";
        } else if (usersBean.usernameExists(username)) {
            error = "This username is already taken.";
        } else if (usersBean.emailExists(email)) {
            error = "An account with this email already exists.";
        }

        if (error != null) {
            request.setAttribute("message", error);
            request.setAttribute("username", username);
            request.setAttribute("email", email);
            request.getRequestDispatcher("/WEB-INF/pages/signup.jsp").forward(request, response);
            return;
        }

        usersBean.createUser(username, email, password, DEFAULT_GROUPS);
        response.sendRedirect(request.getContextPath() + "/Login?registered=true");
    }

    private static String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
