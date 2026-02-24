package server.service; // یا server.router بسته به ساختار پوشه‌های شما

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import common.Packet;
import common.PacketType;
import common.dto.AddBrokerDTO;
import common.dto.AddStockDTO;
import common.dto.RemoveStockDTO;
import common.dto.UserDTO;
import server.model.DatabaseManager;
import server.model.MarketStatus;
import server.util.ServerLogger;

public class AdminService {

    public static Packet<?> handle(Packet<?> packet) {
        ServerLogger.info("AdminService is processing request: " + packet.getType());

        switch (packet.getType()) {
            case OPEN_MARKET:
                MarketStatus.setOpen(true);
                ServerLogger.info("Market was OPENED by admin: " + packet.getSender());
                return new Packet<>(PacketType.OPEN_MARKET, "Market is now OPEN.", "Server");

            case CLOSE_MARKET:
                MarketStatus.setOpen(false);
                ServerLogger.info("Market was CLOSED by admin: " + packet.getSender());
                return new Packet<>(PacketType.CLOSE_MARKET, "Market is now CLOSED.", "Server");

            case ADD_BROKER_USER:
                return addBroker(packet);

            case REMOVE_BROKER_USER:
                return removeBroker(packet);

            case ADD_STOCK:
                return addStock(packet);

            case REMOVE_STOCK:
                return removeStock(packet);

            case VIEW_USERS:
                return viewUsers();
            // سایر کیس‌ها مثل UPDATE_BROKER, UPDATE_STOCK, VIEW_USERS و... //TODO
            // با الگوبرداری از متدهای پایین به راحتی قابل پیاده‌سازی هستند
            case ADMIN_VIEW_TRANSACTIONS:
                return viewAllTransactions();
            default:
                return new Packet<>(PacketType.ERROR, "Action not fully implemented in AdminService yet.", "Server");
        }
    }

    // ==========================================================
    // متدهای عملیاتی دیتابیس (کاملاً امن و ضد کرش)
    // ==========================================================

    private static Packet<?> addBroker(Packet<?> packet) {
        if (!(packet.getPayload() instanceof AddBrokerDTO)) {
            ServerLogger.warning("Invalid payload for ADD_BROKER_USER from " + packet.getSender());
            return new Packet<>(PacketType.ERROR, "Invalid data format sent to server.", "Server");
        }

        AddBrokerDTO dto = (AddBrokerDTO) packet.getPayload();
        String sql = "INSERT INTO users (national_id, name, last_name, password, role, post_id) VALUES (?, ?, ?, ?, 'BROKER', ?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, dto.getBrokerId()); // مطمئن شوید نام متدهای Getter در DTO شما همین است
            pstmt.setString(2, dto.getBrokerName());
            pstmt.setString(3, dto.getBrokerLastName());
            pstmt.setString(4, dto.getPassword());
            pstmt.setString(5, dto.getPostId());

            pstmt.executeUpdate();
            ServerLogger.info("New Broker created: " + dto.getBrokerId());
            return new Packet<>(PacketType.ADD_BROKER_USER, "Broker added successfully!", "Server");

        } catch (SQLException e) {
            // اگر ارور به خاطر تکراری بودن کد ملی باشد (UNIQUE constraint)
            if (e.getMessage().contains("UNIQUE constraint failed")) {
                ServerLogger.info("Failed to add broker. ID already exists: " + dto.getBrokerId());
                return new Packet<>(PacketType.ERROR, "A user with this ID already exists.", "Server");
            }
            ServerLogger.severe("Database error while adding broker", e);
            return new Packet<>(PacketType.ERROR, "Failed to add broker due to server error.", "Server");
        }
    }

    private static Packet<?> removeBroker(Packet<?> packet) {
        if (!(packet.getPayload() instanceof String)) {
            return new Packet<>(PacketType.ERROR, "Invalid ID format.", "Server");
        }

        String brokerId = (String) packet.getPayload();
        // فقط اجازه حذف نقش BROKER را می‌دهیم تا ادمین نتواند اشتباهاً خودش را پاک کند!
        String sql = "DELETE FROM users WHERE national_id = ? AND role = 'BROKER'";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, brokerId);
            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                ServerLogger.info("Broker removed: " + brokerId);
                return new Packet<>(PacketType.REMOVE_BROKER_USER, "Broker removed successfully.", "Server");
            } else {
                return new Packet<>(PacketType.ERROR, "Broker not found or already removed.", "Server");
            }

        } catch (SQLException e) {
            ServerLogger.severe("Database error while removing broker", e);
            return new Packet<>(PacketType.ERROR, "Failed to remove broker.", "Server");
        }
    }

    private static Packet<?> addStock(Packet<?> packet) {
        if (!(packet.getPayload() instanceof AddStockDTO)) {
            return new Packet<>(PacketType.ERROR, "Invalid stock data format.", "Server");
        }

        AddStockDTO dto = (AddStockDTO) packet.getPayload();

        if (dto.getStockPrice().signum() <= 0) {
            return new Packet<>(PacketType.ERROR, "Stock price must be strictly positive.", "Server");
        }

        try {
            int quantity = Integer.parseInt(dto.getStockQuantity());
            if (quantity <= 0) {
                return new Packet<>(PacketType.ERROR,
                        "Stock quantity must be greater than zero.", "Server");
            }
        } catch (NumberFormatException e) {
            return new Packet<>(PacketType.ERROR, "Invalid quantity format.", "Server");
        }

        if (dto.getPurchaseLimit() < 0) {
            return new Packet<>(PacketType.ERROR, "Purchase limit cannot be negative.", "Server");
        }

        String sql = "INSERT INTO stocks (symbol, name, price, quantity, purchase_limit) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, dto.getStockSymbol()); // بر اساس کلاس DTO شما
            pstmt.setString(2, dto.getStockName());
            // تبدیل BigDecimal به String یا Double برای ذخیره در SQLite
            pstmt.setBigDecimal(3, dto.getStockPrice());
            pstmt.setInt(4, Integer.parseInt(dto.getStockQuantity()));
            pstmt.setInt(5, dto.getPurchaseLimit());

            pstmt.executeUpdate();
            ServerLogger.info("New Stock added: " + dto.getStockSymbol());
            return new Packet<>(PacketType.ADD_STOCK, "Stock [" + dto.getStockSymbol() + "] added successfully!",
                    "Server");

        } catch (SQLException e) {
            if (e.getMessage().contains("UNIQUE constraint failed")) {
                return new Packet<>(PacketType.ERROR, "A stock with this symbol already exists.", "Server");
            }
            ServerLogger.severe("Database error while adding stock", e);
            return new Packet<>(PacketType.ERROR, "Failed to add stock.", "Server");
        }
    }

    private static Packet<?> removeStock(Packet<?> packet) {
        if (!(packet.getPayload() instanceof RemoveStockDTO)) {
            return new Packet<>(PacketType.ERROR, "Invalid format.", "Server");
        }

        RemoveStockDTO dto = (RemoveStockDTO) packet.getPayload();
        String sql = "DELETE FROM stocks WHERE symbol = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, dto.getStockSymbol());
            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                ServerLogger.info("Stock removed: " + dto.getStockSymbol());
                return new Packet<>(PacketType.REMOVE_STOCK, "Stock removed successfully.", "Server");
            } else {
                return new Packet<>(PacketType.ERROR, "Stock symbol not found.", "Server");
            }

        } catch (SQLException e) {
            ServerLogger.severe("Database error while removing stock", e);
            return new Packet<>(PacketType.ERROR, "Failed to remove stock.", "Server");
        }
    }

    // اضافه کردن کتابخانه‌های مورد نیاز در بالای فایل

    private static Packet<?> viewUsers() {
        ArrayList<UserDTO> usersList = new ArrayList<>();
        String sql = "SELECT national_id, name, last_name, role, is_banned FROM users";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                UserDTO user = new UserDTO(
                        rs.getString("national_id"),
                        rs.getString("name"),
                        rs.getString("last_name"),
                        rs.getString("role"),
                        rs.getBoolean("is_banned"));
                usersList.add(user);
            }

            // ارسال لیست آبجکت‌ها به جای استرینگ
            return new Packet<>(PacketType.VIEW_USERS, usersList, "Server");

        } catch (SQLException e) {
            ServerLogger.severe("Database error viewing users", e);
            return new Packet<>(PacketType.ERROR, "Failed to load users.", "Server");
        }
    }

    private static Packet<?> viewAllTransactions() {
        java.util.ArrayList<common.dto.AdminTransactionDTO> list = new java.util.ArrayList<>();
        // کوئری برای گرفتن تمام تراکنش‌های کل سیستم به همراه آیدی شخص
        String sql = "SELECT national_id, type, stock_symbol, quantity, price, timestamp FROM transactions ORDER BY timestamp DESC";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                list.add(new common.dto.AdminTransactionDTO(
                        rs.getString("national_id"),
                        rs.getString("type"),
                        rs.getString("stock_symbol"),
                        rs.getInt("quantity"),
                        rs.getBigDecimal("price"),
                        rs.getString("timestamp")));
            }
            return new Packet<>(PacketType.ADMIN_VIEW_TRANSACTIONS, list, "Server");

        } catch (SQLException e) {
            ServerLogger.severe("Database error viewing all transactions for admin", e);
            return new Packet<>(PacketType.ERROR, "Failed to load system transactions.", "Server");
        }
    }
}