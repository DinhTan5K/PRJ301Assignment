<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<!DOCTYPE html>
<html>
<head>
    <title>Lịch sử mua hàng</title>
    <meta charset="UTF-8">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/history.css">
</head>
<body>
<h2>Lịch sử mua hàng</h2>

<table border="1">
    <thead>
    <tr>
        <th>Mã đơn</th>
        <th>Ngày đặt</th>
        <th>Tổng tiền</th>
        <th>Trạng thái</th>
    </tr>
    </thead>
    <tbody id="order-history-body">
    <!-- Dữ liệu sẽ được render ở đây -->
    </tbody>
</table>

<p id="no-orders" style="display:none; color: red; font-weight: bold;">Không có đơn hàng nào.</p>

<script>
    const contextPath = "${pageContext.request.contextPath}";
    console.log("✅ contextPath =", contextPath);

    function isJwtValid(token) {
        if (!token) return false;
        try {
            const payload = JSON.parse(atob(token.split('.')[1]));
            return !payload.exp || (Date.now() / 1000 < payload.exp);
        } catch (e) {
            return false;
        }
    }

    function formatDateTime(dateString) {
        if (!dateString) return "";

        // Chuyển "2025-07-11 22:10:00" thành "2025-07-11T22:10:00"
        const isoString = dateString.replace(" ", "T");

        const date = new Date(isoString);

        if (isNaN(date.getTime())) return dateString; // fallback

        const day = String(date.getDate()).padStart(2, '0');
        const month = String(date.getMonth() + 1).padStart(2, '0');
        const year = date.getFullYear();
        const hours = String(date.getHours()).padStart(2, '0');
        const minutes = String(date.getMinutes()).padStart(2, '0');

        return `${day}/${month}/${year} ${hours}:${minutes}`;
    }




    function loadOrderHistory() {
        const jwt = localStorage.getItem('jwt');
        if (!isJwtValid(jwt)) {
            alert("Bạn cần đăng nhập để xem lịch sử mua hàng.");
            window.location.href = contextPath + '/menu.jsp';
            return;
        }

        fetch(contextPath + '/GetUserOrdersServlet', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ jwt: jwt })
        })
            .then(res => {
                if (!res.ok) throw new Error("Lỗi khi lấy đơn hàng");
                return res.json();
            })
            .then(data => {
                const orders = data.orders;
                const tbody = document.getElementById("order-history-body");
                const noOrders = document.getElementById("no-orders");

                tbody.innerHTML = "";

                if (!orders || orders.length === 0) {
                    noOrders.style.display = "block";
                    return;
                }

                noOrders.style.display = "none";

                orders.forEach(order => {
                    console.log("🕓 Raw orderDate:", order.orderDate); // kiểm tra format
                    const row = document.createElement("tr");
                    row.innerHTML = `
                        <td>\${order.orderId}</td>
                        <td>\${order.orderDate}</td>
                        <td>\${new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(order.totalMoney)}</td>
                        <td>\${order.status}</td>
                    `;
                    tbody.appendChild(row);
                });
            })
            .catch(err => {
                console.error("❌ Lỗi khi load lịch sử:", err);
                alert("Không thể tải lịch sử mua hàng.");
            });
    }

    window.addEventListener('DOMContentLoaded', loadOrderHistory);
</script>
</body>
</html>
