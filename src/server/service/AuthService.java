package server.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import common.Packet;
import common.PacketType;
import common.dto.AuthDTO;
import server.model.DatabaseManager;
import server.util.ServerLogger;
import server.util.TokenManager;

public class AuthService {

    public static Packet<?> handleLogin(Packet<?> packet) {
        String nationalId = null;
        String password = null;

        // ۱. استخراج امنِ اطلاعات بر اساس نوع کلاینت (جلوگیری از ClassCastException)
        if (packet.getPayload() instanceof AuthDTO) {
            // برای ادمین و کاربر عادی
            AuthDTO authData = (AuthDTO) packet.getPayload();
            nationalId = authData.getNationalId(); // فرض بر این است که متد Getter به این نام دارید
            password = authData.getPassword();
        } else if (packet.getPayload() instanceof String) {
            // برای بروکر (که اطلاعات را با : جدا کرده است)
            String[] parts = ((String) packet.getPayload()).split(":");
            if (parts.length == 2) {
                nationalId = parts[0];
                password = parts[1];
            }
        }

        // بررسی اینکه آیا اصلاً دیتایی به درستی استخراج شد یا خیر
        if (nationalId == null || password == null) {
            ServerLogger.warning("Login failed: Malformed payload received from sender: " + packet.getSender());
            return new Packet<>(PacketType.ERROR, "Invalid data format.", "Server");
        }

        // ۲. تعیین نقشِ (Role) مورد انتظار بر اساس نوع درخواستِ کلاینت
        String expectedRole = getExpectedRole(packet.getType());
        if (expectedRole == null) {
            return new Packet<>(PacketType.ERROR, "Unknown authentication type.", "Server");
        }

        // ۳. ارتباط با دیتابیس (استفاده از PreparedStatement برای جلوگیری از حملات SQL
        // Injection)
        String query = "SELECT password, role, is_banned FROM users WHERE national_id = ?";

        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, nationalId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String dbPassword = rs.getString("password");
                String dbRole = rs.getString("role");
                boolean isBanned = rs.getBoolean("is_banned");

                // بررسی مسدود بودن کاربر (مخصوص کاربران عادی و بروکرها)
                if (isBanned) {
                    ServerLogger.info("Login blocked: Banned user attempted to login (" + nationalId + ")");
                    return new Packet<>(PacketType.ERROR, "Your account is banned.", "Server");
                }

                // بررسی تطابق نقش (مثلاً یک کاربر عادی نتواند از طریق نرم‌افزار ادمین لاگین
                // کند!)
                if (!dbRole.equals(expectedRole)) {
                    ServerLogger.warning("SECURITY: User " + nationalId + " tried to login as " + expectedRole
                            + " but is a " + dbRole);
                    return new Packet<>(PacketType.ERROR, "Access denied. Role mismatch.", "Server");
                }

                // بررسی صحت رمز عبور
                if (dbPassword.equals(password)) {
                    // لاگین موفقیت‌آمیز است -> تولید توکن
                    String token = TokenManager.generateToken(nationalId);
                    ServerLogger.info("Successful login for user: " + nationalId + " as " + dbRole);

                    // برگرداندن پکت موفقیت همراه با توکن
                    return new Packet<>(PacketType.AUTH_SUCCESS, token, "Server");
                } else {
                    ServerLogger.info("Login failed: Wrong password for user " + nationalId);
                    return new Packet<>(PacketType.ERROR, "Incorrect password.", "Server");
                }
            } else {
                ServerLogger.info("Login failed: User " + nationalId + " not found in database.");
                return new Packet<>(PacketType.ERROR, "User not found.", "Server");
            }

        } catch (SQLException e) {
            // ثبت خطای دیتابیس در فایل لاگ بدون کرش کردن سرور
            ServerLogger.severe("Database error during authentication for ID: " + nationalId, e);
            return new Packet<>(PacketType.ERROR, "Internal server error during login.", "Server");
        }
    }

    // متد کمکی برای تبدیل PacketType به نام نقش در دیتابیس
    private static String getExpectedRole(PacketType type) {
        switch (type) {
            case ADMIN_AUTH:
                return "ADMIN";
            case BROKER_AUTH:
                return "BROKER";
            case REGULAR_AUTHENTICATION:
                return "REGULAR";
            default:
                return null;
        }
    }
}