package client;

import java.awt.*;
import java.io.*;
import java.math.BigDecimal;
import java.net.Socket;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import common.Packet;
import common.PacketType;
import common.dto.*;

public class RegularUserGUI extends JFrame {
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private String userId;
    private String token;

    // GUI Components
    private JPanel cardsPanel;
    private CardLayout cardLayout;

    // Login Components
    private JTextField idField;
    private JPasswordField passField;

    // Dashboard Components
    private JLabel statusLabel;
    private JLabel balanceLabel;
    private JTable stocksTable;
    private JTable portfolioTable;
    private JTable ordersTable;
    private JTable txTable;
    private JLabel portfolioTotalLabel;

    // Auto-Updater Timer
    private Timer refreshTimer;

    public RegularUserGUI() {
        super("Stock Market Simulator - Regular User");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Connect to server
        connectToServer();

        // Setup UI
        cardLayout = new CardLayout();
        cardsPanel = new JPanel(cardLayout);

        cardsPanel.add(createLoginPanel(), "LOGIN");
        cardsPanel.add(createDashboardPanel(), "DASHBOARD");

        add(cardsPanel);
        cardLayout.show(cardsPanel, "LOGIN");
    }

    private void connectToServer() {
        try {
            socket = new Socket("localhost", 12345);
            out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            in = new ObjectInputStream(socket.getInputStream());
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Failed to connect to server!\n" + e.getMessage(), "Connection Error",
                    JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }

    // --- Thread-Safe Network Method ---
    // این متد بسیار مهم است تا ارسال و دریافت همزمان باعث کرش نشود
    private synchronized Packet<?> sendAndReceive(Packet<?> packet) {
        try {
            out.writeObject(packet);
            out.flush();
            return (Packet<?>) in.readObject();
        } catch (Exception e) {
            e.printStackTrace();
            return new Packet<>(PacketType.ERROR, "Network error: " + e.getMessage(), "Client");
        }
    }

    // ==========================================
    // 1. LOGIN PANEL
    // ==========================================
    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(240, 248, 255));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("Trader Login");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        panel.add(new JLabel("National ID (10 digits):"), gbc);
        idField = new JTextField(15);
        gbc.gridx = 1;
        panel.add(idField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("Password:"), gbc);
        passField = new JPasswordField(15);
        gbc.gridx = 1;
        panel.add(passField, gbc);

        JButton loginBtn = new JButton("Login");
        loginBtn.setBackground(new Color(70, 130, 180));
        loginBtn.setForeground(Color.BLACK);
        loginBtn.setFocusPainted(false);
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        panel.add(loginBtn, gbc);

        loginBtn.addActionListener(e -> attemptLogin());

        return panel;
    }

    private void attemptLogin() {
        String id = idField.getText().trim();
        String pass = new String(passField.getPassword());

        if (!id.matches("^\\d{10}$")
                || !pass.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$")) {
            JOptionPane.showMessageDialog(this, "Invalid ID or Password format!", "Login Failed",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Run network task in background to avoid freezing UI
        new SwingWorker<Packet<?>, Void>() {
            @Override
            protected Packet<?> doInBackground() {
                return sendAndReceive(
                        new Packet<>(PacketType.REGULAR_AUTHENTICATION, new AuthDTO(id, pass), "RegularUserGUI"));
            }

            @Override
            protected void done() {
                try {
                    Packet<?> response = get();
                    if (response.getType() == PacketType.AUTH_SUCCESS) {
                        userId = id;
                        token = (String) response.getPayload();
                        cardLayout.show(cardsPanel, "DASHBOARD");
                        startAutoUpdater();
                        refreshAllData(); // Initial load
                    } else {
                        JOptionPane.showMessageDialog(RegularUserGUI.this, response.getPayload(), "Login Failed",
                                JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        }.execute();
    }

    // ==========================================
    // 2. DASHBOARD PANEL
    // ==========================================
    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // Top Bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(47, 79, 79));
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        statusLabel = new JLabel("Market: Checking...");
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 14));

        balanceLabel = new JLabel("Wallet: $0.00");
        balanceLabel.setForeground(Color.GREEN);
        balanceLabel.setFont(new Font("Arial", Font.BOLD, 14));

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setForeground(Color.BLACK);
        logoutBtn.addActionListener(e -> logout());

        JPanel topLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        topLeft.setOpaque(false);
        topLeft.add(statusLabel);
        topLeft.add(balanceLabel);

        topBar.add(topLeft, BorderLayout.WEST);
        topBar.add(logoutBtn, BorderLayout.EAST);
        panel.add(topBar, BorderLayout.NORTH);

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Market Stocks", createStocksTab());
        tabs.addTab("My Portfolio", createPortfolioTab());
        tabs.addTab("Pending Orders", createOrdersTab());
        tabs.addTab("Transactions", createTxTab());
        tabs.addTab("Wallet & Settings", createSettingsTab());

        panel.add(tabs, BorderLayout.CENTER);

        return panel;
    }

    // --- Tab 1: Stocks ---
    private JPanel createStocksTab() {
        JPanel p = new JPanel(new BorderLayout());
        String[] cols = { "Symbol", "Name", "Price ($)", "Available Qty" };
        stocksTable = new JTable(new DefaultTableModel(cols, 0));
        p.add(new JScrollPane(stocksTable), BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        JButton buyBtn = new JButton("Buy Stock");
        JButton sellBtn = new JButton("Sell Stock");
        JButton refreshBtn = new JButton("Refresh Market");

        buyBtn.addActionListener(e -> handleTrade("BUY"));
        sellBtn.addActionListener(e -> handleTrade("SELL"));
        refreshBtn.addActionListener(e -> refreshAllData());

        bottom.add(buyBtn);
        bottom.add(sellBtn);
        bottom.add(refreshBtn);
        p.add(bottom, BorderLayout.SOUTH);
        return p;
    }

    // --- Tab 2: Portfolio ---
    private JPanel createPortfolioTab() {
        JPanel p = new JPanel(new BorderLayout());
        String[] cols = { "Symbol", "Name", "Quantity", "Current Price ($)", "Total Value ($)" };
        portfolioTable = new JTable(new DefaultTableModel(cols, 0));
        p.add(new JScrollPane(portfolioTable), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        portfolioTotalLabel = new JLabel("Grand Total: $0.00");
        portfolioTotalLabel.setFont(new Font("Arial", Font.BOLD, 14));
        portfolioTotalLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        JButton exportBtn = new JButton("Export to CSV/JSON");
        exportBtn.addActionListener(e -> exportPortfolio());

        bottom.add(portfolioTotalLabel, BorderLayout.WEST);
        bottom.add(exportBtn, BorderLayout.EAST);
        p.add(bottom, BorderLayout.SOUTH);
        return p;
    }

    // --- Tab 3: Orders ---
    private JPanel createOrdersTab() {
        JPanel p = new JPanel(new BorderLayout());
        String[] cols = { "Order ID", "Type", "Symbol", "Quantity", "Price ($)", "Timestamp" };
        ordersTable = new JTable(new DefaultTableModel(cols, 0));
        p.add(new JScrollPane(ordersTable), BorderLayout.CENTER);

        JButton cancelBtn = new JButton("Cancel Selected Order");
        cancelBtn.addActionListener(e -> cancelOrder());
        p.add(cancelBtn, BorderLayout.SOUTH);
        return p;
    }

    // --- Tab 4: Transactions ---
    private JPanel createTxTab() {
        JPanel p = new JPanel(new BorderLayout());
        String[] cols = { "Date & Time", "Type", "Symbol", "Quantity", "Price ($)" };
        txTable = new JTable(new DefaultTableModel(cols, 0));
        p.add(new JScrollPane(txTable), BorderLayout.CENTER);
        return p;
    }

    // --- Tab 5: Settings ---
    private JPanel createSettingsTab() {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);

        JButton withdrawBtn = new JButton("Withdraw Funds");
        JButton changePassBtn = new JButton("Change Password");

        withdrawBtn.addActionListener(e -> withdrawFunds());
        changePassBtn.addActionListener(e -> changePassword());

        gbc.gridx = 0;
        gbc.gridy = 0;
        p.add(withdrawBtn, gbc);
        gbc.gridx = 1;
        gbc.gridy = 0;
        p.add(changePassBtn, gbc);
        return p;
    }

    // ==========================================
    // 3. LOGIC & NETWORK CALLS
    // ==========================================

    private void startAutoUpdater() {
        // آپدیت خودکار تمام جداول هر 10 ثانیه (10000 میلی‌ثانیه)
        refreshTimer = new Timer(10000, e -> refreshAllData());
        refreshTimer.start();
    }

    private void refreshAllData() {
        // انجام در پس‌زمینه تا گرافیک هنگ نکند
        new SwingWorker<Void, Void>() {
            Packet<?> stockRes, portRes, txRes, ordRes, balRes, statRes;

            @Override
            protected Void doInBackground() {
                stockRes = sendAndReceive(new Packet<>(PacketType.VIEW_STOCKS, null, userId, token));
                portRes = sendAndReceive(new Packet<>(PacketType.PORTFOLIO, null, userId, token));
                txRes = sendAndReceive(new Packet<>(PacketType.VIEW_TRANSACTIONS, null, userId, token));
                ordRes = sendAndReceive(new Packet<>(PacketType.VIEW_ORDERS, null, userId, token));
                balRes = sendAndReceive(new Packet<>(PacketType.VIEW_BALANCE, null, userId, token));
                statRes = sendAndReceive(new Packet<>(PacketType.VIEW_MARKET_STATUS, null, userId, token));
                return null;
            }

            @Override
            @SuppressWarnings("unchecked")
            protected void done() {
                try {
                    // Update Status & Balance
                    if (statRes != null && statRes.getPayload() != null)
                        statusLabel.setText("Market: " + statRes.getPayload());
                    if (balRes != null && balRes.getPayload() != null)
                        balanceLabel.setText("Wallet: $" + balRes.getPayload());

                    // Update Stocks Table
                    if (stockRes != null && stockRes.getPayload() instanceof ArrayList) {
                        ArrayList<StockDTO> list = (ArrayList<StockDTO>) stockRes.getPayload();
                        DefaultTableModel m = (DefaultTableModel) stocksTable.getModel();
                        m.setRowCount(0);
                        for (StockDTO s : list)
                            m.addRow(new Object[] { s.getSymbol(), s.getName(), s.getPrice(), s.getQuantity() });
                    }

                    // Update Portfolio Table
                    if (portRes != null && portRes.getPayload() instanceof ArrayList) {
                        ArrayList<PortfolioDTO> list = (ArrayList<PortfolioDTO>) portRes.getPayload();
                        DefaultTableModel m = (DefaultTableModel) portfolioTable.getModel();
                        m.setRowCount(0);
                        double grandTotal = 0;
                        for (PortfolioDTO p : list) {
                            m.addRow(new Object[] { p.getStockSymbol(), p.getStockName(), p.getQuantity(),
                                    p.getCurrentPrice(), p.getTotalValue() });
                            grandTotal += p.getTotalValue();
                        }
                        portfolioTotalLabel.setText(String.format("Grand Total: $%.2f", grandTotal));
                    }

                    // Update Orders Table
                    if (ordRes != null && ordRes.getPayload() instanceof ArrayList) {
                        ArrayList<OrderDTO> list = (ArrayList<OrderDTO>) ordRes.getPayload();
                        DefaultTableModel m = (DefaultTableModel) ordersTable.getModel();
                        m.setRowCount(0);
                        for (OrderDTO o : list)
                            m.addRow(new Object[] { o.getId(), o.getType(), o.getStockSymbol(), o.getQuantity(),
                                    o.getPrice(), o.getTimestamp() });
                    }

                    // Update TX Table
                    if (txRes != null && txRes.getPayload() instanceof ArrayList) {
                        ArrayList<TransactionDTO> list = (ArrayList<TransactionDTO>) txRes.getPayload();
                        DefaultTableModel m = (DefaultTableModel) txTable.getModel();
                        m.setRowCount(0);
                        for (TransactionDTO t : list)
                            m.addRow(new Object[] { t.getTimestamp(), t.getType(), t.getStockSymbol(), t.getQuantity(),
                                    t.getPrice() });
                    }
                } catch (Exception e) {
                }
            }
        }.execute();
    }

    private void handleTrade(String type) {
        JTextField symbolField = new JTextField();
        JTextField qtyField = new JTextField();
        JTextField priceField = new JTextField();
        Object[] message = { "Symbol:", symbolField, "Quantity:", qtyField, "Price ($):", priceField };

        int option = JOptionPane.showConfirmDialog(this, message, type + " Stock", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                String symbol = symbolField.getText().trim();
                int qty = Integer.parseInt(qtyField.getText().trim());
                BigDecimal price = new BigDecimal(priceField.getText().trim());

                PacketType pType = type.equals("BUY") ? PacketType.BUY_STOCK : PacketType.SELL_STOCK;
                Packet<?> res = sendAndReceive(new Packet<>(pType, new BuySellDTO(symbol, qty, price), userId, token));

                JOptionPane.showMessageDialog(this, res.getPayload(), "Trade Result", JOptionPane.INFORMATION_MESSAGE);
                refreshAllData(); // آپدیت فوری جداول بعد از خرید/فروش

            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Invalid input!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void cancelOrder() {
        int row = ordersTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select an order from the table first.", "Warning",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        int orderId = (int) ordersTable.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to cancel Order ID: " + orderId + "?",
                "Confirm", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            Packet<?> res = sendAndReceive(
                    new Packet<>(PacketType.CANCEL_ORDER, new CancelOrderDTO(orderId), userId, token));
            JOptionPane.showMessageDialog(this, res.getPayload(), "Cancel Result", JOptionPane.INFORMATION_MESSAGE);
            refreshAllData();
        }
    }

    private void withdrawFunds() {
        String amountStr = JOptionPane.showInputDialog(this, "Enter amount to withdraw ($):");
        if (amountStr != null && !amountStr.trim().isEmpty()) {
            try {
                BigDecimal amount = new BigDecimal(amountStr.trim());
                Packet<?> res = sendAndReceive(
                        new Packet<>(PacketType.WITHDRAW_FUNDS, new FinancialDTO(userId, amount), userId, token));
                JOptionPane.showMessageDialog(this, res.getPayload(), "Withdrawal", JOptionPane.INFORMATION_MESSAGE);
                refreshAllData();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Invalid amount format.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void changePassword() {
        JPasswordField oldPass = new JPasswordField();
        JPasswordField newPass = new JPasswordField();
        Object[] msg = { "Old Password:", oldPass, "New Password:", newPass };

        if (JOptionPane.showConfirmDialog(this, msg, "Change Password",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            String oldP = new String(oldPass.getPassword());
            String newP = new String(newPass.getPassword());
            Packet<?> res = sendAndReceive(
                    new Packet<>(PacketType.CHANGE_PASSWORD, new ChangePasswordDTO(oldP, newP), userId, token));
            JOptionPane.showMessageDialog(this, res.getPayload(), "Password Update", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void exportPortfolio() {
        Packet<?> response = sendAndReceive(new Packet<>(PacketType.EXPORT_PORTFOLIO, null, userId, token));
        if (response.getType() == PacketType.ERROR || !(response.getPayload() instanceof ArrayList)) {
            JOptionPane.showMessageDialog(this, "Failed to fetch portfolio data for export.", "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        @SuppressWarnings("unchecked")
        ArrayList<PortfolioDTO> portfolio = (ArrayList<PortfolioDTO>) response.getPayload();
        if (portfolio.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Portfolio is empty!", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // GUI File Chooser برای انتخاب محل ذخیره
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Portfolio Export");
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            String path = file.getAbsolutePath();

            Object[] options = { "CSV (Excel)", "JSON" };
            int format = JOptionPane.showOptionDialog(this, "Select Format:", "Export Format",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);

            if (format == 0) { // CSV
                if (!path.endsWith(".csv"))
                    path += ".csv";
                try (PrintWriter writer = new PrintWriter(new FileWriter(path))) {
                    writer.println("Symbol,Name,Quantity,Current Price($),Total Value($)");
                    double total = 0;
                    for (PortfolioDTO p : portfolio) {
                        writer.println(p.getStockSymbol() + "," + p.getStockName() + "," + p.getQuantity() + ","
                                + p.getCurrentPrice() + "," + p.getTotalValue());
                        total += p.getTotalValue();
                    }
                    writer.println(",,,,");
                    writer.println("GRAND TOTAL,,,," + total);
                    JOptionPane.showMessageDialog(this, "Exported successfully to CSV!", "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                } catch (IOException e) {
                    JOptionPane.showMessageDialog(this, "Error writing file: " + e.getMessage(), "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            } else if (format == 1) { // JSON
                if (!path.endsWith(".json"))
                    path += ".json";
                try (PrintWriter writer = new PrintWriter(new FileWriter(path))) {
                    writer.println("[");
                    for (int i = 0; i < portfolio.size(); i++) {
                        PortfolioDTO p = portfolio.get(i);
                        writer.println("  {");
                        writer.println("    \"symbol\": \"" + p.getStockSymbol() + "\",");
                        writer.println("    \"quantity\": " + p.getQuantity() + ",");
                        writer.println("    \"totalValue\": " + p.getTotalValue());
                        writer.print("  }");
                        if (i < portfolio.size() - 1)
                            writer.println(",");
                        else
                            writer.println();
                    }
                    writer.println("]");
                    JOptionPane.showMessageDialog(this, "Exported successfully to JSON!", "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                } catch (IOException e) {
                    JOptionPane.showMessageDialog(this, "Error writing file: " + e.getMessage(), "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    private void logout() {
        if (refreshTimer != null)
            refreshTimer.stop();
        sendAndReceive(new Packet<>(PacketType.LOGOUT, null, userId, token));
        try {
            socket.close();
        } catch (Exception e) {
        }
        System.exit(0);
    }

    // متد اجرایی (Main) برای باز کردن فرم گرافیکی
    public static void main(String[] args) {
        // اعمال استایل ویندوز/سیستم عامل برای زیبایی بیشتر
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            new RegularUserGUI().setVisible(true);
        });
    }
}