window.onload = function () {
    const jwtToken = localStorage.getItem("jwt");
    console.log("Token lấy từ localStorage:", jwtToken);

    if (!jwtToken) {
        alert("Bạn chưa đăng nhập hoặc token hết hạn!");
        return;
    }

    // Lấy thông tin người dùng để fill vào form
    fetch("GetUserInfoServlet?jwt=" + encodeURIComponent(jwtToken))
        .then(response => {
            console.log("Trạng thái phản hồi:", response.status);
            if (response.ok) {
                return response.json();
            } else {
                throw new Error("Không thể lấy thông tin người dùng, mã lỗi: " + response.status);
            }
        })
        .then(data => {
            console.log("Dữ liệu trả về từ server:", data);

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
    const full_name = document.getElementById("full_name").value.trim();
    const email = document.getElementById("email").value.trim();
    const phone = document.getElementById("phone").value.trim();
    const address = document.getElementById("address").value.trim();

    if (!jwtToken) {
        alert("Bạn chưa đăng nhập hoặc token hết hạn!");
        return;
    }

    if (full_name === "" || email === "" || phone === "" || address === "") {
        alert("Vui lòng nhập đầy đủ tất cả các trường!");
        return;
    }

    fetch("UpdateUserInfoServlet", {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({
            jwt: jwtToken,
            full_name: full_name,
            email: email,
            phone: phone,
            address: address
        })
    })
        .then(response => {
            console.log("Trạng thái cập nhật:", response.status);
            if (response.ok) {
                alert("Cập nhật thành công!");

                return fetch("GetUserInfoServlet?jwt=" + encodeURIComponent(jwtToken));
            } else {
                throw new Error("Cập nhật thất bại, mã lỗi: " + response.status);
            }
        })
        .then(response => {
            if (response.ok) {
                return response.json();
            }
        })
        .then(data => {
            if (data) {
                console.log("Dữ liệu sau khi cập nhật:", data);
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
