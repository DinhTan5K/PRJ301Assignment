package Controller;

import DAO.UserDAOImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import Model.*;
import utils.JwtUtils;

@WebServlet(name = "UserLogin", urlPatterns = {"/login"})
@MultipartConfig
public class UserLogin extends HttpServlet {
@Override
protected void doPost(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
    String username = request.getParameter("username");
    String password = request.getParameter("password");
    UserDAOImpl userDAO = new UserDAOImpl();
    response.setCharacterEncoding("UTF-8");
    response.setContentType("application/json;charset=UTF-8");
    PrintWriter out = response.getWriter();

    System.out.println("Attempting to log in with username: " + username);
    User user = userDAO.loginUser(username, password);
    Admin admin = userDAO.loginAdmin(username, password);
    Employee employee = userDAO.loginEmployee(username, password);

    if (admin != null) {
        String token = JwtUtils.generateToken(username, "Admin");
        out.print("{\"success\":true, \"token\":\"" + token + "\", \"isAdmin\":true}");
    } else if (employee != null) {
        String token = JwtUtils.generateToken(username, "Employee");
        out.print("{\"success\":true, \"token\":\"" + token + "\", \"isEmployee\":true}");
    } else if (user != null) {
        String token = JwtUtils.generateToken(username, "User");
        out.print("{\"success\":true, \"token\":\"" + token + "\"}");
    } else {
        out.print("{\"success\":false, \"message\":\"Invalid credentials\"}");
    }


    out.flush();
}


    @Override
    public String getServletInfo() {
        return "Short description";
    }
}
