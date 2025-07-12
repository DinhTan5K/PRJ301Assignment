package Controller;

import DAO.UserDAOImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.json.JSONObject;
import utils.JwtUtils;

import java.io.IOException;

@WebServlet("/UpdateUserInfoServlet")
public class UpdateUserInfoServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = request.getReader().readLine()) != null) {
            sb.append(line);
        }

        try {
            JSONObject json = new JSONObject(sb.toString());
            String jwt = json.getString("jwt");
            String usernameFromToken = JwtUtils.getUsernameFromToken(jwt);

            // Dữ liệu mới
            String username = json.getString("username").trim();
            String password = json.getString("password").trim();
            String full_name = json.getString("full_name").trim();
            String email = json.getString("email").trim();
            String phone = json.getString("phone").trim();
            String address = json.getString("address").trim();

            if (username.isEmpty() || password.isEmpty() || full_name.isEmpty() ||
                    email.isEmpty() || phone.isEmpty() || address.isEmpty()) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

            UserDAOImpl dao = new UserDAOImpl();
            boolean success = dao.updateUserInfo(
                    usernameFromToken, full_name, email, phone, address, username, password
            );

            if (success) {
                response.setStatus(HttpServletResponse.SC_OK);
            } else {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}
