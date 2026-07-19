package vn.gearshop.backend.utils;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

@Component
public class JwtUtils {
    
    // Khóa bí mật (Chữ ký điện tử). Trong thực tế nên đổi thành chuỗi ngẫu nhiên và lưu bảo mật
    private final String SECRET_KEY = "GearShop_Chuyen_Ban_Do_Gaming_Phai_Bao_Mat_123456789"; 
    
    // Thời hạn của Token: 24 tiếng (Tính bằng mili-giây)
    private final long EXPIRATION_TIME = 86400000;

    // Hàm băm khóa bí mật
    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(SECRET_KEY.getBytes());
    }

    // Hàm đúc Token khi khách đăng nhập thành công
    public String generateToken(String username) {
        return Jwts.builder()
                .setSubject(username) // Lưu tên đăng nhập vào trong thẻ
                .setIssuedAt(new Date()) // Ngày cấp
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME)) // Ngày hết hạn
                .signWith(getSigningKey(), SignatureAlgorithm.HS256) // Đóng dấu bảo mật
                .compact(); // Đúc thành chuỗi
    }
    // Hàm giải mã Token để lấy tên đăng nhập
    public String extractUsername(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    // Hàm kiểm tra Token xem có hợp lệ không
    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(getSigningKey()).build().parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            return false; // Token bị làm giả hoặc đã hết hạn
        }
    }
}