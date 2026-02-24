package server.service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import common.Packet;
import common.PacketType;
import common.dto.BuySellDTO;
import common.dto.ChangePasswordDTO;
import common.dto.PortfolioDTO;
import common.dto.StockDTO;
import common.dto.TransactionDTO;
import common.dto.FinancialDTO;
import server.model.DatabaseManager;
import server.model.MarketStatus;
import server.util.ServerLogger;

public class RegularUserService {

    public static Packet<?> handle(Packet<?> packet) {
        ServerLogger.info("RegularUserService processing: " + packet.getType() + " for user: " + packet.getSender());

        switch (packet.getType()) {
            case VIEW_MARKET_STATUS:
                String status = MarketStatus.isOpen() ? "OPEN" : "CLOSED";
                return new Packet<>(PacketType.VIEW_MARKET_STATUS, status, "Server");

            case VIEW_STOCKS:
                return viewStocks();

            case VIEW_TRANSACTIONS:
                return viewTransactions(packet.getSender());

            case PORTFOLIO:
            case EXPORT_PORTFOLIO:
                return viewPortfolio(packet.getSender(), packet.getType());

            case BUY_STOCK:
                return buyStock(packet);

            case SELL_STOCK:
                return sellStock(packet);

            case CHANGE_PASSWORD:
                return changePassword(packet);

            case VIEW_ORDERS:
                return viewOrders(packet.getSender());

            case CANCEL_ORDER:
                return cancelOrder(packet);

            case VIEW_BALANCE:
                return viewBalance(packet.getSender());

            case WITHDRAW_FUNDS:
                return withdrawFunds(packet);

            default:
                return new Packet<>(PacketType.ERROR, "Action not fully implemented in RegularUserService.", "Server");
        }
    }

    // ==========================================================
    // متدهای مالی و کیف پول
    // ==========================================================

    private static Packet<?> viewBalance(String userId) {
        try (Connection conn = DatabaseManager.getConnection()) {
            BigDecimal balance = getUserBalance(conn, userId);
            return new Packet<>(PacketType.VIEW_BALANCE, String.format("%.2f", balance), "Server");
        } catch (SQLException e) {
            ServerLogger.severe("Database error viewing balance for " + userId, e);
            return new Packet<>(PacketType.ERROR, "Failed to load wallet balance.", "Server");
        }
    }

    private static synchronized Packet<?> withdrawFunds(Packet<?> packet) {
        common.dto.FinancialDTO dto = (common.dto.FinancialDTO) packet.getPayload();
        String userId = packet.getSender();
        BigDecimal amountToWithdraw = dto.getAmount();

        if (amountToWithdraw.signum() <= 0) {
            return new Packet<>(PacketType.ERROR, "Withdrawal amount must be strictly positive.", "Server");
        }

        Connection conn = null;
        try {
            conn = DatabaseManager.getConnection();
            conn.setAutoCommit(false);

            if (getUserBalance(conn, userId).compareTo(amountToWithdraw) < 0) {
                conn.rollback();
                return new Packet<>(PacketType.ERROR, "Insufficient funds.", "Server");
            }
            updateUserBalance(conn, userId, amountToWithdraw.negate());
            conn.commit();
            return new Packet<>(PacketType.WITHDRAW_FUNDS, "Successfully withdrew $" + amountToWithdraw, "Server");
        } catch (SQLException e) {
            if (conn != null)
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                }
            return new Packet<>(PacketType.ERROR, "Transaction failed.", "Server");
        } finally {
            if (conn != null)
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                }
        }
    }

    // ==========================================================
    // متدهای مشاهده (Read-Only)
    // ==========================================================

    private static Packet<?> viewPortfolio(String userId, PacketType returnType) {
        ArrayList<PortfolioDTO> portfolioList = new ArrayList<>();
        String sql = "SELECT p.stock_symbol, s.name, p.quantity, s.price " +
                "FROM portfolio p JOIN stocks s ON p.stock_symbol = s.symbol " +
                "WHERE p.national_id = ? AND p.quantity > 0";

        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                PortfolioDTO item = new PortfolioDTO(
                        rs.getString("stock_symbol"),
                        rs.getString("name"),
                        rs.getInt("quantity"),
                        rs.getDouble("price"));
                portfolioList.add(item);
            }

            return new Packet<>(returnType, portfolioList, "Server");

        } catch (SQLException e) {
            ServerLogger.severe("Database error viewing portfolio for " + userId, e);
            return new Packet<>(PacketType.ERROR, "Failed to load portfolio.", "Server");
        }
    }

    private static Packet<?> viewTransactions(String userId) {
        ArrayList<TransactionDTO> transactionsList = new ArrayList<>();
        String sql = "SELECT type, stock_symbol, quantity, price, timestamp FROM transactions WHERE national_id = ? ORDER BY timestamp DESC";

        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                TransactionDTO tx = new TransactionDTO(
                        rs.getString("type"),
                        rs.getString("stock_symbol"),
                        rs.getInt("quantity"),
                        rs.getBigDecimal("price"),
                        rs.getString("timestamp"));
                transactionsList.add(tx);
            }

            return new Packet<>(PacketType.VIEW_TRANSACTIONS, transactionsList, "Server");

        } catch (SQLException e) {
            ServerLogger.severe("Database error viewing transactions for " + userId, e);
            return new Packet<>(PacketType.ERROR, "Failed to load transactions.", "Server");
        }
    }

    // ==========================================================
    // متدهای تراکنشی دیتابیس (موتور تطبیق معاملات)
    // ==========================================================

    private static synchronized Packet<?> buyStock(Packet<?> packet) {
        if (!MarketStatus.isOpen())
            return new Packet<>(PacketType.ERROR, "Market is CLOSED.", "Server");
        if (!(packet.getPayload() instanceof BuySellDTO))
            return new Packet<>(PacketType.ERROR, "Invalid data.", "Server");

        BuySellDTO dto = (BuySellDTO) packet.getPayload();
        String symbol = dto.getStockSymbol();
        int requestedQty = dto.getQuantity();
        BigDecimal proposedPrice = dto.getPrice();
        String buyerId = packet.getSender();

        if (requestedQty <= 0 || proposedPrice.signum() <= 0)
            return new Packet<>(PacketType.ERROR, "Invalid quantity or price.", "Server");
        // ---
        Connection conn = null;
        try {
            conn = DatabaseManager.getConnection();

            // ۱. اول از همه تراکنش دیتابیس را امن می‌کنیم
            conn.setAutoCommit(false);

            BigDecimal totalCost = proposedPrice.multiply(BigDecimal.valueOf(requestedQty));
            BigDecimal currentBalance = getUserBalance(conn, buyerId);

            // ۲. بررسی می‌کنیم کاربر پول کافی دارد یا خیر
            if (currentBalance.compareTo(totalCost) < 0) {
                conn.rollback();
                return new Packet<>(PacketType.ERROR, "Insufficient balance.", "Server");
            }

            // ۳. پول خریدار را **فقط یک بار** کسر (بلوکه) می‌کنیم
            updateUserBalance(conn, buyerId, totalCost.negate());

            int remainingQtyToBuy = requestedQty;
            // ----
            // بخش اول: بررسی عرضه اولیه (IPO)
            String ipoSql = "SELECT price, quantity, purchase_limit FROM stocks WHERE symbol = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(ipoSql)) {
                pstmt.setString(1, symbol);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    BigDecimal ipoPrice = rs.getBigDecimal("price");
                    int ipoQty = rs.getInt("quantity");
                    int purchaseLimit = rs.getInt("purchase_limit");

                    if (ipoQty > 0 && proposedPrice.compareTo(ipoPrice) >= 0) {
                        int currentOwned = getPortfolioQuantity(conn, buyerId, symbol);
                        int allowedToBuy = purchaseLimit > 0 ? Math.max(0, purchaseLimit - currentOwned) : requestedQty;
                        int qtyToBuyFromIPO = Math.min(remainingQtyToBuy, Math.min(ipoQty, allowedToBuy));

                        if (qtyToBuyFromIPO > 0) {
                            updateStockQuantity(conn, symbol, -qtyToBuyFromIPO);
                            addStockToPortfolio(conn, buyerId, symbol, qtyToBuyFromIPO);
                            recordTransaction(conn, buyerId, "BUY_IPO", symbol, qtyToBuyFromIPO, ipoPrice);
                            remainingQtyToBuy -= qtyToBuyFromIPO;

                            // در عرضه اولیه، مابه‌التفاوت پولی که خریدار بیشتر پیشنهاد داده بود را
                            // برمی‌گردانیم
                            // خدایا استاد اینو تست کنه دهنش باز بمونه :)
                            BigDecimal refundAmount = (proposedPrice.subtract(ipoPrice))
                                    .multiply(BigDecimal.valueOf(qtyToBuyFromIPO));
                            if (refundAmount.signum() > 0) {
                                updateUserBalance(conn, buyerId, refundAmount);
                            }
                        }
                    }
                } else {
                    conn.rollback();
                    return new Packet<>(PacketType.ERROR, "Stock symbol not found.", "Server");
                }
            }

            // بخش دوم: بازار ثانویه
            if (remainingQtyToBuy > 0) {
                String matchSql = "SELECT id, national_id, quantity, price FROM orders WHERE type = 'SELL' AND stock_symbol = ? AND price <= ? ORDER BY price ASC, timestamp ASC";
                try (PreparedStatement pstmt = conn.prepareStatement(matchSql)) {
                    pstmt.setString(1, symbol);
                    pstmt.setBigDecimal(2, proposedPrice);
                    ResultSet rs = pstmt.executeQuery();

                    while (rs.next() && remainingQtyToBuy > 0) {
                        int orderId = rs.getInt("id");
                        String sellerId = rs.getString("national_id");
                        int availableSellQty = rs.getInt("quantity");
                        BigDecimal tradePrice = rs.getBigDecimal("price");

                        if (sellerId.equals(buyerId))
                            continue;

                        int tradeQty = Math.min(remainingQtyToBuy, availableSellQty);

                        // انجام معامله P2P
                        addStockToPortfolio(conn, buyerId, symbol, tradeQty);
                        updateOrderQuantity(conn, orderId, -tradeQty);

                        recordTransaction(conn, buyerId, "BUY", symbol, tradeQty, tradePrice);
                        recordTransaction(conn, sellerId, "SELL", symbol, tradeQty, tradePrice);

                        // واریز پول به حساب فروشنده
                        BigDecimal tradeValue = tradePrice.multiply(BigDecimal.valueOf(tradeQty));
                        updateUserBalance(conn, sellerId, tradeValue);

                        // بازگرداندن مابه‌التفاوت به خریدار (اگر سهم را ارزان‌تر از پیشنهادش خرید)
                        BigDecimal buyerRefund = (proposedPrice.subtract(tradePrice))
                                .multiply(BigDecimal.valueOf(tradeQty));
                        if (buyerRefund.signum() > 0) {
                            updateUserBalance(conn, buyerId, buyerRefund);
                        }

                        remainingQtyToBuy -= tradeQty;
                    }
                }
            }

            // بخش سوم: صف انتظار
            if (remainingQtyToBuy > 0) {
                insertOrder(conn, buyerId, "BUY", symbol, remainingQtyToBuy, proposedPrice);
            }

            conn.commit();
            ServerLogger.info("BUY request processed for user " + buyerId + ". Pending: " + remainingQtyToBuy);

            String msg = remainingQtyToBuy == 0 ? "Order completely filled."
                    : "Order partially/fully placed in the order book. Pending: " + remainingQtyToBuy;
            return new Packet<>(PacketType.BUY_STOCK, msg, "Server");

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                }
            }
            ServerLogger.severe("Buy transaction failed", e);
            return new Packet<>(PacketType.ERROR, "Transaction failed.", "Server");
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                }
            }
        }
    }

    private static synchronized Packet<?> sellStock(Packet<?> packet) {
        if (!MarketStatus.isOpen())
            return new Packet<>(PacketType.ERROR, "Market is CLOSED.", "Server");
        if (!(packet.getPayload() instanceof BuySellDTO))
            return new Packet<>(PacketType.ERROR, "Invalid data.", "Server");

        BuySellDTO dto = (BuySellDTO) packet.getPayload();
        String symbol = dto.getStockSymbol();
        int requestedQty = dto.getQuantity();
        BigDecimal proposedPrice = dto.getPrice();
        String sellerId = packet.getSender();

        if (requestedQty <= 0 || proposedPrice.signum() <= 0)
            return new Packet<>(PacketType.ERROR, "Invalid quantity or price.", "Server");

        Connection conn = null;
        try {
            conn = DatabaseManager.getConnection();
            conn.setAutoCommit(false); // ایمن شده

            int currentPortfolio = getPortfolioQuantity(conn, sellerId, symbol);
            if (currentPortfolio < requestedQty) {
                conn.rollback();
                return new Packet<>(PacketType.ERROR, "Not enough shares in portfolio.", "Server");
            }

            // کسر موقت سهام از پورتفوی
            addStockToPortfolio(conn, sellerId, symbol, -requestedQty);

            int remainingQtyToSell = requestedQty;

            String matchSql = "SELECT id, national_id, quantity, price FROM orders WHERE type = 'BUY' AND stock_symbol = ? AND price >= ? ORDER BY price DESC, timestamp ASC";
            try (PreparedStatement pstmt = conn.prepareStatement(matchSql)) {
                pstmt.setString(1, symbol);
                pstmt.setBigDecimal(2, proposedPrice);
                ResultSet rs = pstmt.executeQuery();

                while (rs.next() && remainingQtyToSell > 0) {
                    int orderId = rs.getInt("id");
                    String buyerId = rs.getString("national_id");
                    int availableBuyQty = rs.getInt("quantity");

                    if (buyerId.equals(sellerId))
                        continue;

                    BigDecimal tradePrice = rs.getBigDecimal("price");
                    int tradeQty = Math.min(remainingQtyToSell, availableBuyQty);

                    // انجام معامله
                    addStockToPortfolio(conn, buyerId, symbol, tradeQty);
                    updateOrderQuantity(conn, orderId, -tradeQty);

                    recordTransaction(conn, sellerId, "SELL", symbol, tradeQty, tradePrice);
                    recordTransaction(conn, buyerId, "BUY", symbol, tradeQty, tradePrice);

                    // واریز پول به حساب فروشنده پس از موفقیت معامله
                    BigDecimal tradeValue = tradePrice.multiply(BigDecimal.valueOf(tradeQty));
                    updateUserBalance(conn, sellerId, tradeValue);

                    remainingQtyToSell -= tradeQty;

                }
            }

            if (remainingQtyToSell > 0) {
                insertOrder(conn, sellerId, "SELL", symbol, remainingQtyToSell, proposedPrice);
            }

            conn.commit();
            ServerLogger.info("SELL request processed for user " + sellerId + ". Pending: " + remainingQtyToSell);

            String msg = remainingQtyToSell == 0 ? "Shares completely sold."
                    : "Remaining shares placed in the order book. Pending: " + remainingQtyToSell;
            return new Packet<>(PacketType.SELL_STOCK, msg, "Server");

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                }
            }
            ServerLogger.severe("Sell transaction failed", e);
            return new Packet<>(PacketType.ERROR, "Transaction failed.", "Server");
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                }
            }
        }
    }

    private static Packet<?> cancelOrder(Packet<?> packet) {
        if (!(packet.getPayload() instanceof common.dto.CancelOrderDTO))
            return new Packet<>(PacketType.ERROR, "Invalid data.", "Server");

        int orderId = ((common.dto.CancelOrderDTO) packet.getPayload()).getOrderId();
        String userId = packet.getSender();

        Connection conn = null;
        try {
            conn = DatabaseManager.getConnection();
            conn.setAutoCommit(false); // ایمن شده

            String checkSql = "SELECT type, stock_symbol, quantity, price FROM orders WHERE id = ? AND national_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(checkSql)) {
                pstmt.setInt(1, orderId);
                pstmt.setString(2, userId);
                ResultSet rs = pstmt.executeQuery();

                if (rs.next()) {
                    String type = rs.getString("type");
                    int qty = rs.getInt("quantity");
                    String symbol = rs.getString("stock_symbol");
                    BigDecimal price = rs.getBigDecimal("price");

                    if (type.equals("SELL")) {
                        addStockToPortfolio(conn, userId, symbol, qty);
                    } else if (type.equals("BUY")) {
                        // برگشت پولی که بلوکه شده بود
                        updateUserBalance(conn, userId, price.multiply(BigDecimal.valueOf(qty)));
                    }

                    try (PreparedStatement delStmt = conn.prepareStatement("DELETE FROM orders WHERE id = ?")) {
                        delStmt.setInt(1, orderId);
                        delStmt.executeUpdate();
                    }

                    conn.commit();
                    ServerLogger.info("Order " + orderId + " cancelled by user " + userId);
                    return new Packet<>(PacketType.CANCEL_ORDER, "Order successfully cancelled.", "Server");
                } else {
                    conn.rollback();
                    return new Packet<>(PacketType.ERROR, "Order not found or access denied.", "Server");
                }
            }
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                }
            }
            return new Packet<>(PacketType.ERROR, "Failed to cancel order.", "Server");
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                }
            }
        }
    }

    // ==========================================================
    // متدهای کمکی دیتابیس (بدون نیاز به مدیریت Commit چون درون متدهای دیگر فراخوانی
    // می‌شوند)
    // ==========================================================

    private static BigDecimal getUserBalance(Connection conn, String userId) throws SQLException {
        try (PreparedStatement pstmt = conn.prepareStatement("SELECT balance FROM users WHERE national_id = ?")) {
            pstmt.setString(1, userId);
            ResultSet rs = pstmt.executeQuery();
            return rs.next() ? rs.getBigDecimal("balance") : BigDecimal.valueOf(0.0);
        }
    }

    private static void updateUserBalance(Connection conn, String userId, BigDecimal amountDelta) throws SQLException {
        try (PreparedStatement pstmt = conn
                .prepareStatement("UPDATE users SET balance = balance + ? WHERE national_id = ?")) {
            pstmt.setBigDecimal(1, amountDelta);
            pstmt.setString(2, userId);
            pstmt.executeUpdate();
        }
    }

    private static int getPortfolioQuantity(Connection conn, String userId, String symbol) throws SQLException {
        try (PreparedStatement pstmt = conn
                .prepareStatement("SELECT quantity FROM portfolio WHERE national_id = ? AND stock_symbol = ?")) {
            pstmt.setString(1, userId);
            pstmt.setString(2, symbol);
            ResultSet rs = pstmt.executeQuery();
            return rs.next() ? rs.getInt("quantity") : 0;
        }
    }

    private static void updateStockQuantity(Connection conn, String symbol, int qtyDelta) throws SQLException {
        try (PreparedStatement pstmt = conn
                .prepareStatement("UPDATE stocks SET quantity = quantity + ? WHERE symbol = ?")) {
            pstmt.setInt(1, qtyDelta);
            pstmt.setString(2, symbol);
            pstmt.executeUpdate();
        }
    }

    private static void addStockToPortfolio(Connection conn, String userId, String symbol, int qtyDelta)
            throws SQLException {
        String sql = "INSERT INTO portfolio (national_id, stock_symbol, quantity) VALUES (?, ?, ?) ON CONFLICT(national_id, stock_symbol) DO UPDATE SET quantity = quantity + ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, userId);
            pstmt.setString(2, symbol);
            pstmt.setInt(3, qtyDelta);
            pstmt.setInt(4, qtyDelta);
            pstmt.executeUpdate();
        }
    }

    private static void updateOrderQuantity(Connection conn, int orderId, int qtyDelta) throws SQLException {
        try (PreparedStatement pstmt = conn
                .prepareStatement("UPDATE orders SET quantity = quantity + ? WHERE id = ?")) {
            pstmt.setInt(1, qtyDelta);
            pstmt.setInt(2, orderId);
            pstmt.executeUpdate();
        }
        try (PreparedStatement pstmt = conn.prepareStatement("DELETE FROM orders WHERE quantity <= 0")) {
            pstmt.executeUpdate();
        }
    }

    private static void insertOrder(Connection conn, String userId, String type, String symbol, int qty,
            BigDecimal price)
            throws SQLException {
        try (PreparedStatement pstmt = conn.prepareStatement(
                "INSERT INTO orders (national_id, type, stock_symbol, quantity, price) VALUES (?, ?, ?, ?, ?)")) {
            pstmt.setString(1, userId);
            pstmt.setString(2, type);
            pstmt.setString(3, symbol);
            pstmt.setInt(4, qty);
            pstmt.setBigDecimal(5, price);
            pstmt.executeUpdate();
        }
    }

    private static void recordTransaction(Connection conn, String userId, String type, String symbol, int qty,
            BigDecimal price) throws SQLException {
        String sql = "INSERT INTO transactions (national_id, type, stock_symbol, quantity, price) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, userId);
            pstmt.setString(2, type);
            pstmt.setString(3, symbol);
            pstmt.setInt(4, qty);
            pstmt.setBigDecimal(5, price);
            pstmt.executeUpdate();
        }
    }

    private static Packet<?> changePassword(Packet<?> packet) {
        if (!(packet.getPayload() instanceof ChangePasswordDTO)) {
            return new Packet<>(PacketType.ERROR, "Invalid data format.", "Server");
        }
        ChangePasswordDTO dto = (ChangePasswordDTO) packet.getPayload();
        String userId = packet.getSender();

        String sql = "UPDATE users SET password = ? WHERE national_id = ? AND password = ? AND role = 'REGULAR'";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, dto.getNewPassword());
            pstmt.setString(2, userId);
            pstmt.setString(3, dto.getOldPassword());

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                ServerLogger.info("Regular user " + userId + " changed password.");
                return new Packet<>(PacketType.CHANGE_PASSWORD, "Password updated securely.", "Server");
            } else {
                return new Packet<>(PacketType.ERROR, "Incorrect current password.", "Server");
            }
        } catch (SQLException e) {
            ServerLogger.severe("Database error changing password for " + userId, e);
            return new Packet<>(PacketType.ERROR, "Failed to change password.", "Server");
        }
    }

    private static Packet<?> viewStocks() {
        ArrayList<StockDTO> stocksList = new ArrayList<>();

        // کوئری ترکیبی برای استخراج کمترین قیمت و مجموع سهام موجود (عرضه اولیه + صف
        // فروش کاربران)
        String sql = "SELECT " +
                "s.symbol, s.name, s.price AS ipo_price, s.quantity AS ipo_qty, " +
                "MIN(o.price) AS lowest_ask, SUM(o.quantity) AS secondary_qty " +
                "FROM stocks s " +
                "LEFT JOIN orders o ON s.symbol = o.stock_symbol AND o.type = 'SELL' AND o.quantity > 0 " +
                "GROUP BY s.symbol, s.name, s.price, s.quantity";

        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                String symbol = rs.getString("symbol");
                String name = rs.getString("name");
                double ipoPrice = rs.getDouble("ipo_price");
                int ipoQty = rs.getInt("ipo_qty");

                // خواندن کمترین قیمت از سفارشات فروش ثانویه
                double lowestAsk = rs.getDouble("lowest_ask");
                boolean hasSecondaryOrders = !rs.wasNull(); // بررسی اینکه آیا اصلا سفارش فروشی در بازار هست؟
                int secondaryQty = rs.getInt("secondary_qty");

                double finalPrice = ipoPrice;
                // محاسبه کل سهم‌های موجود در بازار برای این نماد
                int totalQty = ipoQty + (hasSecondaryOrders ? secondaryQty : 0);

                // منطق پیدا کردن کمترین قیمت واقعی
                if (ipoQty > 0 && hasSecondaryOrders) {
                    finalPrice = Math.min(ipoPrice, lowestAsk); // اگر هم عرضه اولیه هست هم کاربری می‌فروشد، ارزان‌ترین
                                                                // را انتخاب کن
                } else if (ipoQty == 0 && hasSecondaryOrders) {
                    finalPrice = lowestAsk; // اگر عرضه اولیه تمام شده، فقط قیمت فروشنده ثانویه را نشان بده
                }
                // اگر (ipoQty == 0) و کسی هم فروشنده نبود، همان قیمت ipoPrice به عنوان تاریخچه
                // نمایش داده می‌شود ولی تعداد 0 خواهد بود.

                StockDTO stock = new StockDTO(symbol, name, finalPrice, totalQty);
                stocksList.add(stock);
            }

            return new Packet<>(PacketType.VIEW_STOCKS, stocksList, "Server");

        } catch (SQLException e) {
            ServerLogger.severe("Database error viewing stocks", e);
            return new Packet<>(PacketType.ERROR, "Failed to load stocks.", "Server");
        }
    }

    private static Packet<?> viewOrders(String userId) {
        java.util.ArrayList<common.dto.OrderDTO> ordersList = new java.util.ArrayList<>();
        String sql = "SELECT id, type, stock_symbol, quantity, price, timestamp FROM orders WHERE national_id = ? ORDER BY timestamp DESC";

        try (java.sql.Connection conn = DatabaseManager.getConnection();
                java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, userId);
            java.sql.ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                common.dto.OrderDTO order = new common.dto.OrderDTO(
                        rs.getInt("id"),
                        rs.getString("type"),
                        rs.getString("stock_symbol"),
                        rs.getInt("quantity"),
                        rs.getBigDecimal("price"),
                        rs.getString("timestamp"));
                ordersList.add(order);
            }

            return new Packet<>(PacketType.VIEW_ORDERS, ordersList, "Server");

        } catch (java.sql.SQLException e) {
            ServerLogger.severe("Database error viewing pending orders for " + userId, e);
            return new Packet<>(PacketType.ERROR, "Failed to load pending orders.", "Server");
        }
    }
}