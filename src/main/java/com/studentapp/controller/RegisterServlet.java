package com.studentapp.controller;

import com.studentapp.dao.StudentDAO;
import com.studentapp.model.Student;
import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;
import java.io.IOException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    private StudentDAO studentDAO;

    @Override
    public void init() {
        studentDAO = new StudentDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Show registration form
        request.getRequestDispatcher("/register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Get form data
        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String yearStr = request.getParameter("year");

        // Validation
        boolean isValid = true;
        String errorMessage = "";

        if (name == null || name.trim().isEmpty()) {
            isValid = false;
            errorMessage = "Name is required.";
        } else if (email == null || email.trim().isEmpty()) {
            isValid = false;
            errorMessage = "Email is required.";
        } else if (yearStr == null || yearStr.trim().isEmpty()) {
            isValid = false;
            errorMessage = "Year is required.";
        } else if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            isValid = false;
            errorMessage = "Invalid email format.";
        } else {
            try {
                int year = Integer.parseInt(yearStr);
                if (year < 2000 || year > 2030) {
                    isValid = false;
                    errorMessage = "Year must be between 2000 and 2030.";
                }
            } catch (NumberFormatException e) {
                isValid = false;
                errorMessage = "Year must be a number.";
            }
        }

        // Check if email already exists
        if (isValid && studentDAO.emailExists(email)) {
            isValid = false;
            errorMessage = "Email already registered.";
        }

        if (!isValid) {
            request.setAttribute("error", errorMessage);
            request.setAttribute("name", name);
            request.setAttribute("email", email);
            request.setAttribute("year", yearStr);
            request.getRequestDispatcher("/register.jsp").forward(request, response);
            return;
        }

        // Create student object
        Student student = new Student(name, email, Integer.parseInt(yearStr));

        // Add to database
        boolean success = studentDAO.addStudent(student);

        if (success) {
            // Redirect to show all students on success
            response.sendRedirect(request.getContextPath() + "/show_all");
        } else {
            request.setAttribute("error", "Registration failed. Please try again.");
            request.getRequestDispatcher("/register.jsp").forward(request, response);
        }
    }
}