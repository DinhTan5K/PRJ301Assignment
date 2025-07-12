package Controller;


import Model.Dbconnect;
import Model.Order;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

@WebServlet(name = "getNewOrders", urlPatterns = {"/new_orders"})
public class GetNewOrdersServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json;charset=UTF-8");

        List<Order> orderList = new ArrayList<>();
        Dbconnect db = new Dbconnect();

        try (Connection con = db.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM Orders WHERE status != N'Đã giao' ORDER BY order_date DESC");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Order o = new Order();
                o.setOrderId(rs.getInt("order_id"));
                o.setUserId(rs.getInt("user_id"));
                o.setOrderDate(rs.getTimestamp("order_date"));
                String total = rs.getString("total_money").replace(",", ".");
                o.setTotalMoney(Double.parseDouble(total));
                o.setStatus(rs.getString("status"));
                orderList.add(o);
            }

            // Convert to JSON
            JSONArray jsonArray = new JSONArray();
            for (Order o : orderList) {
                JSONObject obj = new JSONObject();
                obj.put("order_id", o.getOrderId());
                obj.put("user_id", o.getUserId());
                obj.put("order_date", o.getOrderDate());
                obj.put("total_money", o.getTotalMoney());
                obj.put("status", o.getStatus());
                jsonArray.put(obj);
            }

            response.getWriter().write(jsonArray.toString());

        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}