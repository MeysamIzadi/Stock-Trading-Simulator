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

public class BrokerUserGUI extends JFrame {
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private String brokerId;
    private String token;

    // متغیری برای ذخیره آیدی کاربری که تراکنش‌هایش در حال مانیتور شدن است
    private String monitoredUserId = null;

    // GUI Components
    private JPanel cardsPanel;
    private CardLayout cardLayout;

    // Login Components
    private JTextField idField;
    private JPasswordField passField;

    // Dashboard Components
    private JLabel statusLabel;
    private JTable usersTable;
    private JTable txTable;
    private JTextField searchTxField;

    // Auto-Updater Timer
    private Timer refreshTimer;

    public BrokerUserGUI() {
        super("Stock Market Simulator - Broker Dashboard");
        setSize(950, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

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

    // متد امن و همگام‌سازی شده برای جلوگیری از تداخل ارسال و دریافت در شبکه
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
        panel.setBackground(new Color(245, 245, 250));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("Broker Login");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 26));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        panel.add(new JLabel("Broker ID (10 digits):"), gbc);
        idField = new JTextField(15);
        gbc.gridx = 1;
        panel.add(idField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("Password:"), gbc);
        passField = new JPasswordField(15);
        gbc.gridx = 1;
        panel.add(passField, gbc);

        JButton loginBtn = new JButton("Login to Dashboard");
        loginBtn.setBackground(new Color(60, 60, 60));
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

        new SwingWorker<Packet<?>, Void>() {
            @Override
            protected Packet<?> doInBackground() {
                // ارسال رشته لاگین با فرمت id:password
                return sendAndReceive(new Packet<>(PacketType.BROKER_AUTH, id + ":" + pass, "BrokerUserGUI"));
            }

            @Override
            protected void done() {
                try {
                    Packet<?> response = get();
                    if (response.getType() == PacketType.AUTH_SUCCESS) {
                        brokerId = id;
                        token = (String) response.getPayload();
                        statusLabel.setText("Active Broker: " + brokerId);
                        cardLayout.show(cardsPanel, "DASHBOARD");
                        startAutoUpdater();
                        refreshAllData();
                    } else {
                        JOptionPane.showMessageDialog(BrokerUserGUI.this, response.getPayload(), "Login Failed",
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
        topBar.setBackground(new Color(40, 44, 52));
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        statusLabel = new JLabel("Active Broker: Loading...");
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 15));

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBackground(new Color(220, 53, 69));
        logoutBtn.setForeground(Color.BLACK);
        logoutBtn.setFocusPainted(false);
        logoutBtn.addActionListener(e -> logout());

        topBar.add(statusLabel, BorderLayout.WEST);
        topBar.add(logoutBtn, BorderLayout.EAST);
        panel.add(topBar, BorderLayout.NORTH);

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Users Management", createUsersTab());
        tabs.addTab("Monitor Transactions", createTxTab());
        tabs.addTab("Financial & Settings", createSettingsTab());

        panel.add(tabs, BorderLayout.CENTER);

        return panel;
    }

    // --- Tab 1: Users Management ---
    private JPanel createUsersTab() {
        JPanel p = new JPanel(new BorderLayout());
        String[] cols = { "National ID", "Name", "Last Name", "Role", "Account Status" };
        usersTable = new JTable(new DefaultTableModel(cols, 0));
        p.add(new JScrollPane(usersTable), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton addBtn = new JButton("Add Regular User");
        JButton updateBtn = new JButton("Update Selected User");
        JButton banBtn = new JButton("Ban Selected");
        JButton unbanBtn = new JButton("Unban Selected");

        addBtn.addActionListener(e -> addRegularUser());
        updateBtn.addActionListener(e -> updateRegularUser());
        banBtn.addActionListener(e -> handleBan(true));
        unbanBtn.addActionListener(e -> handleBan(false));

        bottom.add(addBtn);
        bottom.add(updateBtn);
        bottom.add(banBtn);
        bottom.add(unbanBtn);
        p.add(bottom, BorderLayout.SOUTH);
        return p;
    }

    // --- Tab 2: Transaction Monitor ---
    private JPanel createTxTab() {
        JPanel p = new JPanel(new BorderLayout());

        JPanel topSearch = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topSearch.add(new JLabel("Enter Regular User ID to Monitor: "));
        searchTxField = new JTextField(15);
        JButton searchBtn = new JButton("Start Monitoring");
        JButton clearBtn = new JButton("Clear");

        searchBtn.addActionListener(e -> {
            String targetId = searchTxField.getText().trim();
            if (targetId.matches("^\\d{10}$")) {
                monitoredUserId = targetId;
                refreshAllData(); // آپدیت فوری جدول تراکنش‌ها
            } else {
                JOptionPane.showMessageDialog(this, "Invalid ID format.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        clearBtn.addActionListener(e -> {
            monitoredUserId = null;
            searchTxField.setText("");
            ((DefaultTableModel) txTable.getModel()).setRowCount(0);
        });

        topSearch.add(searchTxField);
        topSearch.add(searchBtn);
        topSearch.add(clearBtn);

        String[] cols = { "Date & Time", "Type", "Symbol", "Quantity", "Price ($)" };
        txTable = new JTable(new DefaultTableModel(cols, 0));

        p.add(topSearch, BorderLayout.NORTH);
        p.add(new JScrollPane(txTable), BorderLayout.CENTER);
        return p;
    }

    // --- Tab 3: Settings & Financial ---
    private JPanel createSettingsTab() {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);

        JButton depositBtn = new JButton("Deposit to User Wallet");
        JButton changePassBtn = new JButton("Change Broker Password");

        depositBtn.setPreferredSize(new Dimension(220, 40));
        changePassBtn.setPreferredSize(new Dimension(220, 40));

        depositBtn.addActionListener(e -> depositToUser());
        changePassBtn.addActionListener(e -> changePassword());

        gbc.gridx = 0;
        gbc.gridy = 0;
        p.add(depositBtn, gbc);
        gbc.gridx = 1;
        gbc.gridy = 0;
        p.add(changePassBtn, gbc);
        return p;
    }

    // ==========================================
    // 3. LOGIC & NETWORK CALLS
    // ==========================================

    private void startAutoUpdater() {
        // آپدیت خودکار داده‌ها هر 10 ثانیه در پس‌زمینه
        refreshTimer = new Timer(10000, e -> refreshAllData());
        refreshTimer.start();
    }

    private void refreshAllData() {
        new SwingWorker<Void, Void>() {
            Packet<?> usersRes, txRes;

            @Override
            protected Void doInBackground() {
                // دریافت لیست همه کاربران عادی
                usersRes = sendAndReceive(new Packet<>(PacketType.BROKER_VIEW_REGULAR_USERS, null, brokerId, token));

                // اگر بروکری در حال مانیتور تراکنش‌های یک شخص خاص است، آن را هم بگیر
                if (monitoredUserId != null) {
                    txRes = sendAndReceive(
                            new Packet<>(PacketType.BROKER_VIEW_TRANSACTIONS, monitoredUserId, brokerId, token));
                }
                return null;
            }

            @Override
            @SuppressWarnings("unchecked")
            protected void done() {
                try {
                    // بروزرسانی جدول کاربران
                    if (usersRes != null && usersRes.getPayload() instanceof ArrayList) {
                        ArrayList<UserDTO> list = (ArrayList<UserDTO>) usersRes.getPayload();
                        DefaultTableModel m = (DefaultTableModel) usersTable.getModel();
                        m.setRowCount(0);
                        for (UserDTO u : list) {
                            String status = u.isBanned() ? "BANNED" : "ACTIVE";
                            m.addRow(new Object[] { u.getNationalId(), u.getName(), u.getLastName(), u.getRole(),
                                    status });
                        }
                    }

                    // بروزرسانی جدول مانیتور تراکنش‌ها
                    if (txRes != null) {
                        if (txRes.getType() == PacketType.ERROR) {
                            // متوقف کردن مانیتورینگ اگر یوزر پیدا نشد
                            monitoredUserId = null;
                            JOptionPane.showMessageDialog(BrokerUserGUI.this, txRes.getPayload(), "Monitor Error",
                                    JOptionPane.ERROR_MESSAGE);
                        } else if (txRes.getPayload() instanceof ArrayList) {
                            ArrayList<TransactionDTO> list = (ArrayList<TransactionDTO>) txRes.getPayload();
                            DefaultTableModel m = (DefaultTableModel) txTable.getModel();
                            m.setRowCount(0);
                            for (TransactionDTO t : list) {
                                m.addRow(new Object[] { t.getTimestamp(), t.getType(), t.getStockSymbol(),
                                        t.getQuantity(), t.getPrice() });
                            }
                        }
                    }
                } catch (Exception e) {
                }
            }
        }.execute();
    }

    private void addRegularUser() {
        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField lastField = new JTextField();
        JTextField postField = new JTextField();
        JPasswordField passField = new JPasswordField();
        JTextField depositField = new JTextField("0");

        Object[] msg = {
                "National ID (10 digits):", idField,
                "First Name:", nameField,
                "Last Name:", lastField,
                "Post ID (10 digits):", postField,
                "Password:", passField,
                "Initial Deposit ($):", depositField
        };

        if (JOptionPane.showConfirmDialog(this, msg, "Add Regular User",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                String id = idField.getText().trim();
                String name = nameField.getText().trim();
                String last = lastField.getText().trim();
                String post = postField.getText().trim();
                String pass = new String(passField.getPassword());
                BigDecimal deposit = new BigDecimal(depositField.getText().trim());

                AddRegularUserDTO dto = new AddRegularUserDTO(id, name, last, pass, post, deposit);
                Packet<?> res = sendAndReceive(new Packet<>(PacketType.ADD_REGULAR_USER, dto, brokerId, token));
                JOptionPane.showMessageDialog(this, res.getPayload(), "Result", JOptionPane.INFORMATION_MESSAGE);
                refreshAllData();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Invalid input data format.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void updateRegularUser() {
        int row = usersTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user from the table to update.", "Selection Required",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String targetId = (String) usersTable.getValueAt(row, 0);

        JTextField nameField = new JTextField((String) usersTable.getValueAt(row, 1));
        JTextField lastField = new JTextField((String) usersTable.getValueAt(row, 2));
        JTextField postField = new JTextField();
        JPasswordField passField = new JPasswordField();

        Object[] msg = {
                "Updating User: " + targetId,
                "New First Name:", nameField,
                "New Last Name:", lastField,
                "New Post ID (10 digits):", postField,
                "New Password:", passField
        };

        if (JOptionPane.showConfirmDialog(this, msg, "Update User",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                UpdateRegularUserDTO dto = new UpdateRegularUserDTO(
                        targetId,
                        nameField.getText().trim(),
                        lastField.getText().trim(),
                        new String(passField.getPassword()),
                        postField.getText().trim());
                Packet<?> res = sendAndReceive(new Packet<>(PacketType.UPDATE_REGULAR_USER, dto, brokerId, token));
                JOptionPane.showMessageDialog(this, res.getPayload(), "Result", JOptionPane.INFORMATION_MESSAGE);
                refreshAllData();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Invalid input data format.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleBan(boolean ban) {
        int row = usersTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user from the table first.", "Selection Required",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        String targetId = (String) usersTable.getValueAt(row, 0);
        PacketType type = ban ? PacketType.BAN_REGULAR_USER : PacketType.UNBAN_REGULAR_USER;

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to change ban status for User: " + targetId + "?", "Confirm",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            Packet<?> res = sendAndReceive(new Packet<>(type, targetId, brokerId, token));
            JOptionPane.showMessageDialog(this, res.getPayload(), "Status Update", JOptionPane.INFORMATION_MESSAGE);
            refreshAllData();
        }
    }

    private void depositToUser() {
        JTextField idField = new JTextField();
        JTextField amountField = new JTextField();
        Object[] msg = { "Regular User ID:", idField, "Amount to Deposit ($):", amountField };

        if (JOptionPane.showConfirmDialog(this, msg, "Deposit Funds",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                String targetId = idField.getText().trim();
                BigDecimal amount = new BigDecimal(amountField.getText().trim());

                Packet<?> res = sendAndReceive(
                        new Packet<>(PacketType.DEPOSIT_TO_USER, new FinancialDTO(targetId, amount), brokerId, token));
                JOptionPane.showMessageDialog(this, res.getPayload(), "Deposit Result",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Invalid amount format.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void changePassword() {
        JPasswordField oldPass = new JPasswordField();
        JPasswordField newPass = new JPasswordField();
        Object[] msg = { "Old Password:", oldPass, "New Password:", newPass };

        if (JOptionPane.showConfirmDialog(this, msg, "Change My Password",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            String oldP = new String(oldPass.getPassword());
            String newP = new String(newPass.getPassword());
            Packet<?> res = sendAndReceive(
                    new Packet<>(PacketType.CHANGE_BROKER_PASS, new ChangePasswordDTO(oldP, newP), brokerId, token));
            JOptionPane.showMessageDialog(this, res.getPayload(), "Password Update", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void logout() {
        if (refreshTimer != null)
            refreshTimer.stop();
        sendAndReceive(new Packet<>(PacketType.LOGOUT, null, brokerId, token));
        try {
            socket.close();
        } catch (Exception e) {
        }
        System.exit(0);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            new BrokerUserGUI().setVisible(true);
        });
    }
}