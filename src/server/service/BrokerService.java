package server.service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import common.Packet;
import common.PacketType;
import common.dto.AddRegularUserDTO;
import common.dto.ChangePasswordDTO;
import common.dto.UpdateRegularUserDTO;
import server.model.DatabaseManager;
import server.util.ServerLogger;

public class BrokerService {

    public static Packet<?> handle(Packet<?> packet) {
        ServerLogger.info(
                "BrokerService is processing request: " + packet.getType() + " from Broker: " + packet.getSender());

        switch (packet.getType()) {
            case ADD_REGULAR_USER:
                return addRegularUser(packet);

            case UPDATE_REGULAR_USER:
                return updateRegularUser(packet);

            case BAN_REGULAR_USER:
                return banRegularUser(packet, true); // true = ban

            case UNBAN_REGULAR_USER:
                return banRegularUser(packet, false); // false = unban

            case CHANGE_BROKER_PASS:
                return changeBrokerPassword(packet);

            case DEPOSIT_TO_USER:
                return depositToUser(packet); // CHECK later

            case BROKER_VIEW_TRANSACTIONS:
                return viewUserTransactions(packet);

            case BROKER_VIEW_REGULAR_USERS:
                return viewRegularUsers();
            default:
                return new Packet<>(PacketType.ERROR, "Action not fully implemented in BrokerService yet.", "Server");
        }
    }

    // ==========================================================
    // متدهای عملیاتی دیتابیس (کاملاً امن و ضد کرش)
    // ==========================================================

    private static Packet<?> addRegularUser(Packet<?> packet) {
        // ۱. بررسی امنیت تایپ داده‌ها
        if (!(packet.getPayload() instanceof AddRegularUserDTO)) {
            ServerLogger.warning("Invalid payload for ADD_REGULAR_USER from broker " + packet.getSender());
            return new Packet<>(PacketType.ERROR, "Invalid data format sent to server.", "Server");
        }

        AddRegularUserDTO dto = (AddRegularUserDTO) packet.getPayload();
        // نقش کاربر مستقیماً در دیتابیس REGULAR ثبت می‌شود تا بروکر نتواند نقش دیگری
        // بسازد
        String sql = "INSERT INTO users (national_id, name, last_name, password, role, post_id, balance, is_banned) VALUES (?, ?, ?, ?, 'REGULAR', ?, ?, 0)";

        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, dto.getNationalId());
            pstmt.setString(2, dto.getName());
            pstmt.setString(3, dto.getLastName());
            pstmt.setString(4, dto.getPassword());
            pstmt.setString(5, dto.getPostId());
            pstmt.setBigDecimal(6, dto.getInitialBalance());

            pstmt.executeUpdate();
            ServerLogger.info("New Regular User created: " + dto.getNationalId() + " by Broker: " + packet.getSender());
            return new Packet<>(PacketType.ADD_REGULAR_USER, "Regular user added successfully!", "Server");

        } catch (SQLException e) {
            // جلوگیری از کرش هنگام ساخت کاربر تکراری
            if (e.getMessage().contains("UNIQUE constraint failed")) {
                return new Packet<>(PacketType.ERROR, "A user with this National ID already exists.", "Server");
            }
            ServerLogger.severe("Database error while adding regular user", e);
            return new Packet<>(PacketType.ERROR, "Failed to add user due to server error.", "Server");
        }
    }

    private static Packet<?> updateRegularUser(Packet<?> packet) {
        if (!(packet.getPayload() instanceof UpdateRegularUserDTO)) {
            return new Packet<>(PacketType.ERROR, "Invalid data format sent to server.", "Server");
        }

        UpdateRegularUserDTO dto = (UpdateRegularUserDTO) packet.getPayload();
        // فقط اجازه آپدیت کاربرانی را می‌دهیم که نقش REGULAR دارند
        String sql = "UPDATE users SET name = ?, last_name = ?, password = ?, post_id = ? WHERE national_id = ? AND role = 'REGULAR'";

        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, dto.getNewName());
            pstmt.setString(2, dto.getNewLastName());
            pstmt.setString(3, dto.getNewPassword());
            pstmt.setString(4, dto.getNewPostId());
            pstmt.setString(5, dto.getNationalId());

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                ServerLogger.info("Regular User updated: " + dto.getNationalId() + " by Broker: " + packet.getSender());
                return new Packet<>(PacketType.UPDATE_REGULAR_USER, "User updated successfully.", "Server");
            } else {
                return new Packet<>(PacketType.ERROR, "User not found or is not a regular user.", "Server");
            }

        } catch (SQLException e) {
            ServerLogger.severe("Database error while updating regular user", e);
            return new Packet<>(PacketType.ERROR, "Failed to update user.", "Server");
        }
    }

    private static Packet<?> banRegularUser(Packet<?> packet, boolean isBanned) {
        if (!(packet.getPayload() instanceof String)) {
            return new Packet<>(PacketType.ERROR, "Invalid ID format.", "Server");
        }

        String targetUserId = (String) packet.getPayload();
        int banStatus = isBanned ? 1 : 0;

        // ایمنی: فقط کاربران REGULAR قابل مسدود شدن هستند (بروکر نمی‌تواند ادمین را بن
        // کند!)
        String sql = "UPDATE users SET is_banned = ? WHERE national_id = ? AND role = 'REGULAR'";

        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, banStatus);
            pstmt.setString(2, targetUserId);

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                String action = isBanned ? "BANNED" : "UNBANNED";
                ServerLogger.info("User " + targetUserId + " was " + action + " by Broker: " + packet.getSender());
                return new Packet<>(packet.getType(), "User successfully " + action.toLowerCase() + ".", "Server");
            } else {
                return new Packet<>(PacketType.ERROR, "User not found or cannot be banned by a broker.", "Server");
            }

        } catch (SQLException e) {
            ServerLogger.severe("Database error while changing ban status", e);
            return new Packet<>(PacketType.ERROR, "Failed to change user status.", "Server");
        }
    }

    private static Packet<?> changeBrokerPassword(Packet<?> packet) {
        if (!(packet.getPayload() instanceof ChangePasswordDTO)) {
            return new Packet<>(PacketType.ERROR, "Invalid data format.", "Server");
        }

        ChangePasswordDTO dto = (ChangePasswordDTO) packet.getPayload();
        String brokerId = packet.getSender(); // آیدی خود بروکری که درخواست داده

        // بررسی می‌کنیم که هم آیدی درست باشد، هم پسورد قدیمی، و هم نقشش واقعاً BROKER
        // باشد
        String sql = "UPDATE users SET password = ? WHERE national_id = ? AND password = ? AND role = 'BROKER'";

        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, dto.getNewPassword());
            pstmt.setString(2, brokerId);
            pstmt.setString(3, dto.getOldPassword());

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                ServerLogger.info("Broker " + brokerId + " changed their password.");
                return new Packet<>(PacketType.CHANGE_BROKER_PASS, "Password changed successfully.", "Server");
            } else {
                ServerLogger.warning("Failed password change attempt for Broker: " + brokerId);
                return new Packet<>(PacketType.ERROR, "Incorrect current password or account error.", "Server");
            }

        } catch (SQLException e) {
            ServerLogger.severe("Database error while changing broker password", e);
            return new Packet<>(PacketType.ERROR, "Failed to change password.", "Server");
        }
    }

    private static Packet<?> depositToUser(Packet<?> packet) {
        common.dto.FinancialDTO dto = (common.dto.FinancialDTO) packet.getPayload();
        String targetId = dto.getTargetUserId();
        BigDecimal amount = dto.getAmount();
        String brokerId = packet.getSender();

        if (amount.signum() <= 0) {
            return new Packet<>(PacketType.ERROR, "Deposit amount must be positive.", "Server");
        }

        String sql = "UPDATE users SET balance = balance + ? WHERE national_id = ? AND role = 'REGULAR'";
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setBigDecimal(1, amount);
            pstmt.setString(2, targetId);
            if (pstmt.executeUpdate() > 0) {
                ServerLogger.info("Broker [" + brokerId + "] deposited $" + amount + " to user [" + targetId + "]");
                return new Packet<>(PacketType.DEPOSIT_TO_USER, "Successfully deposited $" + amount, "Server");
            }
            return new Packet<>(PacketType.ERROR, "Regular User not found.", "Server");
        } catch (SQLException e) {
            ServerLogger.severe("Database error during deposit for broker " + brokerId, e); // add by copilot
            return new Packet<>(PacketType.ERROR, "Database error during deposit.", "Server");
        }
    }

    private static Packet<?> viewUserTransactions(Packet<?> packet) {
        String targetUserId = (String) packet.getPayload();
        java.util.ArrayList<common.dto.TransactionDTO> list = new java.util.ArrayList<>();

        String checkSql = "SELECT national_id FROM users WHERE national_id = ? AND role = 'REGULAR'";
        String txSql = "SELECT type, stock_symbol, quantity, price, timestamp FROM transactions WHERE national_id = ? ORDER BY timestamp DESC";

        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement checkStmt = conn.prepareStatement(checkSql);
                PreparedStatement txStmt = conn.prepareStatement(txSql)) {

            checkStmt.setString(1, targetUserId);
            if (!checkStmt.executeQuery().next()) {
                return new Packet<>(PacketType.ERROR, "Regular User not found.", "Server");
            }

            txStmt.setString(1, targetUserId);
            ResultSet rsTx = txStmt.executeQuery();
            while (rsTx.next()) {
                list.add(new common.dto.TransactionDTO(rsTx.getString("type"), rsTx.getString("stock_symbol"),
                        rsTx.getInt("quantity"), rsTx.getBigDecimal("price"), rsTx.getString("timestamp")));
            }
            return new Packet<>(PacketType.BROKER_VIEW_TRANSACTIONS, list, "Server");
        } catch (SQLException e) {
            ServerLogger.severe("Database error viewing transactions for user " + targetUserId, e); // add by copilot
            return new Packet<>(PacketType.ERROR, "Failed to load transactions.", "Server");
        }
    }

    private static Packet<?> viewRegularUsers() {
        java.util.ArrayList<common.dto.UserDTO> usersList = new java.util.ArrayList<>();
        String sql = "SELECT national_id, name, last_name, role, is_banned FROM users WHERE role = 'REGULAR'";

        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                common.dto.UserDTO user = new common.dto.UserDTO(
                        rs.getString("national_id"),
                        rs.getString("name"),
                        rs.getString("last_name"),
                        rs.getString("role"),
                        rs.getBoolean("is_banned"));
                usersList.add(user);
            }
            return new Packet<>(PacketType.BROKER_VIEW_REGULAR_USERS, usersList, "Server");

        } catch (SQLException e) {
            ServerLogger.severe("Database error viewing regular users for broker", e);
            return new Packet<>(PacketType.ERROR, "Failed to load regular users.", "Server");
        }
    }
}