package Controller;

import DAO.UserDAOImpl;
import Model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.json.JSONObject;
import utils.JwtUtils;

import java.io.IOException;

@WebServlet("/GetUserInfoServlet")
public class GetUserInfoServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json;charset=UTF-8");

        String jwt = request.getParameter("jwt");

        if (jwt == null || jwt.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        try {
            String username = JwtUtils.getUsernameFromToken(jwt);

            UserDAOImpl dao = new UserDAOImpl();
            User user = dao.getUserByUsername(username);

            if (user != null) {
                JSONObject json = new JSONObject();
                json.put("username", user.getUsername());
                json.put("password", user.getPassword());
                json.put("full_name", user.getFull_name());
                json.put("email", user.getEmail());
                json.put("phone", user.getPhone());
                json.put("address", user.getAddress());

                response.getWriter().write(json.toString());
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}
