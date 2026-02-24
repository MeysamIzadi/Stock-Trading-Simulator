package server.router;

import common.Packet;
import common.PacketType;
import server.util.ServerLogger;
import server.util.TokenManager;
// import server.service.AdminService;
// import server.service.BrokerService;
// import server.service.RegularUserService;
// import server.service.AuthService;

public class PacketRouter {

    public static Packet<?> route(Packet<?> packet) {
        // ۱. لایه دفاعی اول: مقابله با پکت‌های مخدوش و Null
        if (packet == null || packet.getType() == null) {
            ServerLogger.warning("SECURITY ALERT: Router received a null packet or packet with null type!");
            return new Packet<>(PacketType.ERROR, "Invalid packet format.", "Server");
        }

        try {
            ServerLogger
                    .info("Routing packet type: [" + packet.getType() + "] from sender: [" + packet.getSender() + "]");

            // ۲. تشخیص درخواست‌های ورود (که نیاز به توکن ندارند)
            if (isAuthRequest(packet.getType())) {
                // ارسال مستقیم پکت به سرویس احراز هویت
                return server.service.AuthService.handleLogin(packet);

            }

            // ۳. لایه دفاعی دوم: بررسی امنیتی توکن برای تمامی درخواست‌های دیگر
            if (!TokenManager.validateToken(packet.getToken(), packet.getSender())) {
                ServerLogger.warning("SECURITY ALERT: Unauthorized access attempt by ID: " + packet.getSender());
                return new Packet<>(PacketType.ERROR, "Unauthorized! Invalid or expired token.", "Server");
            }

            // ۴. مسیریابی (Routing) پکت‌های معتبر به سرویس‌های مربوطه
            switch (packet.getType()) {

                // ------- Admin Requests -------
                case OPEN_MARKET:
                case CLOSE_MARKET:
                case ADD_BROKER_USER:
                case REMOVE_BROKER_USER:
                case UPDATE_BROKER_USER:
                case VIEW_USERS:
                case ADD_STOCK:
                case REMOVE_STOCK:
                case UPDATE_STOCK:
                case GET_LOGS:
                case ADMIN_VIEW_TRANSACTIONS:
                    return server.service.AdminService.handle(packet);

                // ------- Broker Requests -------
                case ADD_REGULAR_USER:
                case UPDATE_REGULAR_USER:
                case BAN_REGULAR_USER:
                case UNBAN_REGULAR_USER:
                case CHANGE_BROKER_PASS:
                case DEPOSIT_TO_USER:
                case BROKER_VIEW_TRANSACTIONS:
                case BROKER_VIEW_REGULAR_USERS:
                    return server.service.BrokerService.handle(packet);

                // ------- Regular / Shared Requests -------
                case BUY_STOCK:
                case SELL_STOCK:
                case PORTFOLIO:
                case EXPORT_PORTFOLIO:
                case CHANGE_PASSWORD:
                case VIEW_MARKET_STATUS:
                case VIEW_STOCKS:
                case VIEW_TRANSACTIONS:
                case VIEW_ORDERS: // Add this line
                case CANCEL_ORDER: // Add this line too
                case VIEW_BALANCE: // Add this line as well
                case WITHDRAW_FUNDS: // Add this line as well
                    return server.service.RegularUserService.handle(packet);

                // ------- System Requests -------
                case LOGOUT:
                    TokenManager.removeToken(packet.getToken());
                    return new Packet<>(packet.getType(), "Logged out successfully.", "Server");

                default:
                    ServerLogger.warning("Router could not map packet type: " + packet.getType());
                    return new Packet<>(PacketType.ERROR, "Unknown Request.", "Server");
            }

        } catch (Exception e) {
            // ۵. لایه دفاعی سوم: تله جهانی خطاهای سرور (Global Catch-All)
            // اگر در لایه‌های پایین‌تر (مثل دیتابیس) اروری رخ دهد که هندل نشده باشد، برنامه
            // اینجا نجات پیدا می‌کند.
            ServerLogger.severe("CRITICAL ERROR while routing packet: " + packet.getType(), e);
            return new Packet<>(PacketType.ERROR, "Internal Server Error occurred. Please try again later.", "Server");
        }
    }

    // متد کمکی برای تشخیص نوع درخواست‌های ورود
    private static boolean isAuthRequest(PacketType type) {
        return type == PacketType.ADMIN_AUTH ||
                type == PacketType.BROKER_AUTH ||
                type == PacketType.REGULAR_AUTHENTICATION;
    }
}