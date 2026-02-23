package server.util;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class TokenManager {
    // نگهداری توکن‌ها در رم. کلید: توکن، مقدار: آیدی کاربر
    private static final Map<String, String> activeTokens = new ConcurrentHashMap<>();

    // تولید توکن جدید هنگام لاگین موفق
    public static String generateToken(String userId) {
        String token = UUID.randomUUID().toString();
        activeTokens.put(token, userId);
        ServerLogger.info("Token generated for user: " + userId);
        return token;
    }

    // اعتبارسنجی توکن (آیا این توکن اصلا وجود دارد؟)
    public static boolean validateToken(String token, String senderId) {
        if (token == null || senderId == null) {
            return false;
        }
        String mappedUserId = activeTokens.get(token);
        // بررسی می‌کند که آیا توکن متعلق به همان کسی است که ادعا می‌کند؟
        return senderId.equals(mappedUserId);
    }

    // پاک کردن توکن هنگام خروج
    public static void removeToken(String token) {
        if (token != null) {
            activeTokens.remove(token);
            ServerLogger.info("Token removed securely.");
        }
    }
}