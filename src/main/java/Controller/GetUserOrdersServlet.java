package Controller;

import DAO.OrderDAOImpl;
import DAO.UserDAOImpl;
import Model.Order;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.json.JSONArray;
import org.json.JSONObject;
import utils.JwtUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.List;

@WebServlet("/GetUserOrdersServlet")
public class GetUserOrdersServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json; charset=UTF-8");

        StringBuilder sb = new StringBuilder();
        String line;
        try (BufferedReader reader = request.getReader()) {
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }

        try {
            // Parse request body
            JSONObject json = new JSONObject(sb.toString());
            String jwt = json.getString("jwt");

            // Lấy username từ JWT
            String username = JwtUtils.getUsernameFromToken(jwt);

            // Lấy user_id từ username
            UserDAOImpl userDAO = new UserDAOImpl();
            int userId = userDAO.getUserId(username);

            // Lấy danh sách đơn hàng theo user_id
            OrderDAOImpl orderDAO = new OrderDAOImpl();
            List<Order> orders = orderDAO.getOrdersByUserId(userId);
            System.out.println("JWT = " + jwt);
            System.out.println("orders = " + orders);


            // Chuyển danh sách thành JSON array
            JSONArray orderArray = new JSONArray();
            for (Order order : orders) {
                JSONObject orderJson = new JSONObject();
                orderJson.put("orderId", order.getOrderId());
                orderJson.put("orderDate", order.getOrderDate().toString());
                orderJson.put("totalMoney", order.getTotalMoney());
                orderJson.put("status", order.getStatus());

                orderArray.put(orderJson);
            }

            // Trả về JSON
            JSONObject result = new JSONObject();
            result.put("orders", orderArray);

            response.setStatus(HttpServletResponse.SC_OK);
            response.getWriter().write(result.toString());

        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/plain");
        response.getWriter().write("GetUserOrdersServlet is working (GET method)");
    }

}
