<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>Thông tin tài khoản</title>

    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/update.css">
</head>
<body>
<h2>Cập nhật thông tin</h2>

<label>Username:</label>
<input type="text" id="username" required><br>

<label>Password:</label>
<input type="password" id="password" placeholder="*****" required><br>

<label>Họ và tên:</label>
<input type="text" id="full_name" required><br>

<label>Email:</label>
<input type="email" id="email" required><br>

<label>Số điện thoại:</label>
<input type="text" id="phone" required><br>

<label>Địa chỉ:</label>
<input type="text" id="address"><br>

<button onclick="updateUserInfo()">Lưu thay đổi</button>
<p id="status-message" style="font-weight: bold;"></p>

<script>
    window.onload = function () {
        const jwtToken = localStorage.getItem("jwt");
        if (!jwtToken) {
            alert("Bạn chưa đăng nhập hoặc token hết hạn!");
            return;
        }

        fetch("GetUserInfoServlet?jwt=" + encodeURIComponent(jwtToken))
            .then(response => {
                if (response.ok) return response.json();
                else throw new Error("Không thể lấy thông tin người dùng, mã lỗi: " + response.status);
            })
            .then(data => {
                console.log("Dữ liệu trả về từ server:", data);
                document.getElementById("username").value = data.username || "";
                document.getElementById("full_name").value = data.full_name || "";
                document.getElementById("email").value = data.email || "";
                document.getElementById("phone").value = data.phone || "";
                document.getElementById("address").value = data.address || "";
            })
            .catch(error => {
                console.error("Lỗi khi lấy thông tin:", error);
                alert("Có lỗi khi tải thông tin tài khoản.");
            });
    };

    function updateUserInfo() {
        const jwtToken = localStorage.getItem("jwt");
        const username = document.getElementById("username").value.trim();
        const password = document.getElementById("password").value.trim();
        const full_name = document.getElementById("full_name").value.trim();
        const email = document.getElementById("email").value.trim();
        const phone = document.getElementById("phone").value.trim();
        const address = document.getElementById("address").value.trim();

        if (!jwtToken || !username || !password || !full_name || !email || !phone || !address) {
            alert("Vui lòng nhập đầy đủ tất cả các trường!");
            return;
        }

        fetch("UpdateUserInfoServlet", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({
                jwt: jwtToken,
                username: username,
                password: password,
                full_name: full_name,
                email: email,
                phone: phone,
                address: address
            })
        })
            .then(response => {
                if (response.ok) {
                    alert("Cập nhật thành công!");
                    return fetch("GetUserInfoServlet?jwt=" + encodeURIComponent(jwtToken));
                } else {
                    throw new Error("Cập nhật thất bại, mã lỗi: " + response.status);
                }
            })
            .then(response => response.ok ? response.json() : null)
            .then(data => {

                if (data) {
                    document.getElementById("username").value = data.username || "";
                    document.getElementById("password").value = data.password || "";
                    document.getElementById("full_name").value = data.full_name || "";
                    document.getElementById("email").value = data.email || "";
                    document.getElementById("phone").value = data.phone || "";
                    document.getElementById("address").value = data.address || "";
                }
            })
            .catch(error => {
                console.error("Lỗi khi cập nhật:", error);
                alert("Có lỗi xảy ra, vui lòng thử lại sau.");
            });
    }
</script>
</body>
</html>
