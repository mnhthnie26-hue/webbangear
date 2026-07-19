const navbarHTML = `
    <nav class="navbar">
        <div class="logo" onclick="location.href='index.html'">🎮 GEARSHOP</div>
        <div class="nav-links">
            <a href="index.html" class="nav-item">Cửa hàng</a>
            <a href="dashboard.html" class="nav-item">Dashboard</a>
            <a href="login.html" class="nav-item">Đăng nhập</a>
        </div>
        <div class="cart-badge" onclick="location.href='cart.html'">
            🛒 <span id="cart-count">0</span>
        </div>
    </nav>
`;

const footerHTML = `
    <footer class="footer">
        <div class="footer-container">
            <div class="footer-col">
                <h2>🎮 GEARSHOP</h2>
                <p>
                    Cửa hàng chuyên cung cấp chuột, bàn phím, tai nghe,
                    màn hình và phụ kiện gaming chính hãng.
                </p>
            </div>

            <div class="footer-col">
                <h3>Danh mục</h3>
                <a href="index.html">Sản phẩm</a>
                <a href="cart.html">Giỏ hàng</a>
                <a href="order-history.html">Đơn hàng</a>
                <a href="login.html">Đăng nhập</a>
            </div>

            <div class="footer-col">
                <h3>Hỗ trợ</h3>
                <a href="#">Chính sách bảo hành</a>
                <a href="#">Chính sách đổi trả</a>
                <a href="#">Hướng dẫn mua hàng</a>
                <a href="#">Liên hệ hỗ trợ</a>
            </div>

            <div class="footer-col">
                <h3>Liên hệ</h3>
                <p>📍 TP. Hồ Chí Minh, Việt Nam</p>
                <p>📞 0123 456 789</p>
                <p>✉️ gearshop@gmail.com</p>
                <div class="footer-socials">
                    <span>🌐</span>
                    <span>📘</span>
                    <span>📷</span>
                    <span>🎵</span>
                </div>
            </div>
        </div>

        <div class="footer-bottom">
            © 2026 GEARSHOP. All rights reserved.
        </div>
    </footer>
`;

// Thêm navbar vào đầu trang
document.body.insertAdjacentHTML('afterbegin', navbarHTML);

// Thêm footer vào cuối trang
document.body.insertAdjacentHTML('beforeend', footerHTML);

// Thêm khung chứa Toast vào góc màn hình
document.body.insertAdjacentHTML('beforeend', '<div id="toast-container"></div>');

// CSS cho footer nếu style.css chưa có
const layoutStyle = `
    <style>
        .footer {
            background: #111;
            color: #fff;
            margin-top: 80px;
            border-top: 1px solid #222;
            font-family: Arial, sans-serif;
        }

        .footer-container {
            max-width: 1200px;
            margin: 0 auto;
            padding: 45px 30px;
            display: grid;
            grid-template-columns: 2fr 1fr 1fr 1.4fr;
            gap: 35px;
        }

        .footer-col h2 {
            color: var(--primary, #ff416c);
            font-size: 26px;
            margin-bottom: 15px;
            letter-spacing: 1px;
        }

        .footer-col h3 {
            color: #fff;
            font-size: 17px;
            margin-bottom: 16px;
            border-left: 4px solid var(--primary, #ff416c);
            padding-left: 10px;
        }

        .footer-col p {
            color: #b5b5b5;
            line-height: 1.7;
            font-size: 14px;
            margin: 8px 0;
        }

        .footer-col a {
            display: block;
            color: #b5b5b5;
            text-decoration: none;
            margin-bottom: 10px;
            font-size: 14px;
            transition: 0.2s;
        }

        .footer-col a:hover {
            color: var(--primary, #ff416c);
            padding-left: 4px;
        }

        .footer-socials {
            display: flex;
            gap: 12px;
            margin-top: 14px;
        }

        .footer-socials span {
            width: 34px;
            height: 34px;
            background: #1d1d1d;
            border: 1px solid #333;
            border-radius: 50%;
            display: flex;
            align-items: center;
            justify-content: center;
            cursor: pointer;
            transition: 0.2s;
        }

        .footer-socials span:hover {
            background: var(--primary, #ff416c);
            border-color: var(--primary, #ff416c);
        }

        .footer-bottom {
            text-align: center;
            padding: 18px 10px;
            color: #aaa;
            background: #0b0b0b;
            font-size: 13px;
            border-top: 1px solid #222;
        }

        @media (max-width: 900px) {
            .footer-container {
                grid-template-columns: 1fr 1fr;
            }
        }

        @media (max-width: 600px) {
            .footer-container {
                grid-template-columns: 1fr;
                padding: 35px 22px;
            }
        }
    </style>
`;

document.head.insertAdjacentHTML('beforeend', layoutStyle);

// Hàm gọi thông báo nổi
function showToast(message, type = 'success') {
    const container = document.getElementById('toast-container');

    const toast = document.createElement('div');
    toast.className = `toast ${type}`;
    toast.innerText = message;

    container.appendChild(toast);

    setTimeout(() => toast.classList.add('show'), 100);

    setTimeout(() => {
        toast.classList.remove('show');
        setTimeout(() => toast.remove(), 400);
    }, 3000);
}