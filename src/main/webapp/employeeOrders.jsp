<%@ page contentType="text/html;charset=UTF-8" %>
<html>
<head>
    <title>Đơn hàng mới</title>
    <link rel="stylesheet" href="css/employeeOrders.css">
    <script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
</head>
<body>
<h2>Đơn hàng đang chờ xử lý</h2>
<table id="orderTable">
    <thead>
    <tr>
        <th>Order ID</th>
        <th>User ID</th>
        <th>Ngày đặt</th>
        <th>Tổng tiền</th>
        <th>Trạng thái hiện tại</th>
        <th>Cập nhật trạng thái</th>
    </tr>
    </thead>
    <tbody></tbody>
</table>

<script>
    function updateStatus(orderId) {
        const select = document.getElementById(`status-` + orderId);
        const newStatus = select.value;

        $.ajax({
            url: 'updateOrderStatus',
            method: 'POST',
            contentType: 'application/json',
            data: JSON.stringify({ orderId, newStatus }),
            success: function (response) {
                if (response.success) {
                    alert('Cập nhật trạng thái thành công');
                    loadOrders();
                } else {
                    alert('Cập nhật thất bại, vui lòng thử lại');
                }
            },
            error: function () {
                alert('Lỗi khi gửi yêu cầu cập nhật');
            }
        });
    }

    function loadOrders() {
        $.ajax({
            url: 'new_orders',
            method: 'GET',
            success: function (data) {
                const tbody = $("#orderTable tbody");
                tbody.empty();
                data.forEach(order => {
                    const row = `
            <tr>
              <td>\${order.order_id}</td>
              <td>\${order.user_id}</td>
              <td>\${new Date(order.order_date).toLocaleString()}</td>
              <td>\${order.total_money.toLocaleString()} VND</td>
              <td>\${order.status}</td>
              <td>
               <select id="status-\${order.order_id}">
                      <option selected>Chờ xử lý</option>
                      <option>Đã nhận</option>
                      <option>Đang làm</option>
                      <option>Đã giao</option>
                </select>

                <button onclick="updateStatus(\${order.order_id})">Cập nhật</button>
              </td>
            </tr>`;
                    tbody.append(row);
                });
            }
        });
    }

    loadOrders();
    setInterval(loadOrders, 5000);
</script>

</body>
</html>
