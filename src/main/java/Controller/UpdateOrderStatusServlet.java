package Controller;

import DAO.OrderDAOImpl;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;

import org.json.JSONObject;

@WebServlet("/updateOrderStatus")
public class UpdateOrderStatusServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        StringBuilder sb = new StringBuilder();
        String line;
        try (BufferedReader reader = request.getReader()) {
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }

        JSONObject json = new JSONObject(sb.toString());
        int orderId = json.getInt("orderId");
        String newStatus = json.getString("newStatus");

        OrderDAOImpl dao = new OrderDAOImpl();
        boolean success = dao.updateOrderStatus(orderId, newStatus);

        response.setContentType("application/json");
        JSONObject res = new JSONObject();
        res.put("success", success);
        response.getWriter().write(res.toString());
    }
}
