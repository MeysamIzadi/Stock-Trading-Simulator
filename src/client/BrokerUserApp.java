package client;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.math.BigDecimal;
import java.net.Socket;
import java.util.Scanner;

import common.Packet;
import common.PacketType;
import common.BrokerRequsetType;
import common.dto.AddRegularUserDTO;
import common.dto.UpdateRegularUserDTO;
import common.dto.ChangePasswordDTO;

public class BrokerUserApp {
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private Scanner scanner;
    private BrokerRequsetType request;
    private String brokerId; // store broker id after authentication
    private String token; // store token after authentication

    public BrokerUserApp() {
        try {
            socket = new Socket("localhost", 12345);

            out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();

            in = new ObjectInputStream(socket.getInputStream());

            scanner = new Scanner(System.in);
        } catch (IOException e) {
            System.err.println("Failed to connect to server: " + e.getMessage());
        }
    }

    public void authenticateBroker() {
        System.out.println("=====================Broker Authentication======================");
        String nationalId = getUserInput("|| Enter Broker ID: ");
        String password = getUserInput("|| Enter password: ");

        String nationalIdRegex = "^\\d{10}$";
        String passwordRegex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$";

        if (!nationalId.matches(nationalIdRegex)) {
            System.out.println("|| Invalid Broker ID. Must be 10 digits.");
            authenticateBroker();
            return;
        }

        if (!password.matches(passwordRegex)) {
            System.out.println(
                    "Invalid password. Must contain at least 8 characters, uppercase, lowercase, digit, and special character.");
            authenticateBroker();
            return;
        }

        sendToServer(nationalId, password);
        Packet<String> packet = (Packet<String>) receivePacket();
        if (packet != null && packet.getType() == PacketType.AUTH_SUCCESS) {
            System.out.println("Authentication successful.");
            this.brokerId = nationalId;
            this.token = packet.getPayload();
            getRequest();
        } else {
            System.out.println("Authentication failed.");
            authenticateBroker();
            return;
        }
    }

    public void getRequest() {
        String regId;
        String regName;
        String regLastName;
        String regPassword;
        String postId;
        Packet<?> response;

        System.out.println("=====================Broker Requests======================");
        System.out.println("|| 1. Add Regular User");
        System.out.println("|| 2. Update Regular User");
        System.out.println("|| 3. Ban Regular User");
        System.out.println("|| 4. Unban Regular User");
        System.out.println("|| 5. Change My Password");
        System.out.println("|| 6. Deposit to an User Wallet");
        System.out.println("|| 7. Monitor User Transactions");
        System.out.println("|| 8. View Regular Users");
        System.out.println("|| 9. Logout");

        String choice = getUserInput("|| Enter your choice: ");
        try {
            int choiceInt = Integer.parseInt(choice);
            // انتخاب‌ها بین 1 تا 9 است (گزینه لاگین در تابع قبل هندل شد)
            if (choiceInt < 1 || choiceInt > 9) {
                throw new NumberFormatException();
            }
            request = BrokerRequsetType.values()[choiceInt - 1];

            switch (request) {
                case ADD_REGULAR_USER:
                    while (true) {
                        regId = getUserInput("|| Enter Regular User ID (10 digits): ");
                        if (!regId.matches("^\\d{10}$")) {
                            System.out.println("|| Invalid User ID. Must be 10 digits.");
                            continue;
                        }
                        break;
                    }
                    while (true) {
                        regName = getUserInput("|| Enter user name: ");
                        if (regName.trim().isEmpty()) {
                            System.out.println("|| Name cannot be empty.");
                            continue;
                        }
                        break;
                    }
                    while (true) {
                        regLastName = getUserInput("|| Enter user last name: ");
                        if (regLastName.trim().isEmpty()) {
                            System.out.println("|| Last name cannot be empty.");
                            continue;
                        }
                        break;
                    }
                    while (true) {
                        postId = getUserInput("|| Enter post ID (10 digits): ");
                        if (!postId.matches("^\\d{10}$")) {
                            System.out.println("|| Invalid post ID. Must be 10 digits.");
                            continue;
                        }
                        break;
                    }
                    while (true) {
                        regPassword = getUserInput("|| Enter user password: ");
                        if (!regPassword
                                .matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$")) {
                            System.out.println(
                                    "|| Invalid password. Must contain at least 8 characters, uppercase, lowercase, digit, and special character.");
                            continue;
                        }
                        break;
                    }
                    String initialDepositStr;
                    while (true) {
                        initialDepositStr = getUserInput("|| Enter initial deposit amount: ");
                        if (!initialDepositStr.matches("^\\d+(\\.\\d{1,2})?$")) {
                            System.out
                                    .println("|| Invalid amount. Must be a valid number with up to 2 decimal places.");
                            continue;
                        }
                        break;
                    }
                    sendPacket(new Packet<>(PacketType.ADD_REGULAR_USER,
                            new AddRegularUserDTO(regId, regName, regLastName, regPassword, postId,
                                    new BigDecimal(initialDepositStr)),
                            this.brokerId, token));
                    response = (Packet<String>) receivePacket();
                    System.out.println("|| Response from server: " + response.getPayload());
                    break;

                case UPDATE_REGULAR_USER:
                    while (true) {
                        regId = getUserInput("|| Enter Regular User ID to update: ");
                        if (!regId.matches("^\\d{10}$")) {
                            System.out.println("|| Invalid User ID. Must be 10 digits.");
                            continue;
                        }
                        break;
                    }
                    while (true) {
                        regName = getUserInput("|| Enter new user name: ");
                        if (regName.trim().isEmpty()) {
                            System.out.println("|| Name cannot be empty.");
                            continue;
                        }
                        break;
                    }
                    while (true) {
                        regLastName = getUserInput("|| Enter new user last name: ");
                        if (regLastName.trim().isEmpty()) {
                            System.out.println("|| Last name cannot be empty.");
                            continue;
                        }
                        break;
                    }
                    while (true) {
                        postId = getUserInput("|| Enter new post ID (10 digits): ");
                        if (!postId.matches("^\\d{10}$")) {
                            System.out.println("|| Invalid post ID. Must be 10 digits.");
                            continue;
                        }
                        break;
                    }
                    while (true) {
                        regPassword = getUserInput("|| Enter new user password: ");
                        if (!regPassword
                                .matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$")) {
                            System.out.println(
                                    "|| Invalid password. Must contain at least 8 characters, uppercase, lowercase, digit, and special character.");
                            continue;
                        }
                        break;
                    }
                    sendPacket(new Packet<>(PacketType.UPDATE_REGULAR_USER,
                            new UpdateRegularUserDTO(regId, regName, regLastName, regPassword, postId),
                            this.brokerId, token));
                    response = (Packet<String>) receivePacket();
                    System.out.println("|| Response from server: " + response.getPayload());
                    break;

                case BAN_USER:
                    while (true) {
                        regId = getUserInput("|| Enter Regular User ID to BAN: ");
                        if (!regId.matches("^\\d{10}$")) {
                            System.out.println("|| Invalid User ID. Must be 10 digits.");
                            continue;
                        }
                        break;
                    }
                    // برای بن کردن فقط آیدی را ارسال می‌کنیم
                    sendPacket(new Packet<>(PacketType.BAN_REGULAR_USER, regId, this.brokerId, token));
                    response = (Packet<String>) receivePacket();
                    System.out.println("|| Response from server: " + response.getPayload());
                    break;

                case UNBAN_USER:
                    while (true) {
                        regId = getUserInput("|| Enter Regular User ID to UNBAN: ");
                        if (!regId.matches("^\\d{10}$")) {
                            System.out.println("|| Invalid User ID. Must be 10 digits.");
                            continue;
                        }
                        break;
                    }
                    sendPacket(new Packet<>(PacketType.UNBAN_REGULAR_USER, regId, this.brokerId, token));
                    response = (Packet<String>) receivePacket();
                    System.out.println("|| Response from server: " + response.getPayload());
                    break;
                //
                case CHANGE_PASS:
                    String oldPassword = getUserInput("|| Enter your current password: ");
                    String newPassword;
                    while (true) {
                        newPassword = getUserInput("|| Enter your NEW password: ");
                        if (!newPassword
                                .matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$")) {
                            System.out.println(
                                    "|| Invalid password. Must contain at least 8 characters, uppercase, lowercase, digit, and special character.");
                            continue;
                        }
                        break;
                    }
                    sendPacket(new Packet<>(PacketType.CHANGE_BROKER_PASS,
                            new ChangePasswordDTO(oldPassword, newPassword),
                            this.brokerId, token));
                    response = (Packet<String>) receivePacket();
                    System.out.println("|| Response from server: " + response.getPayload());
                    break;

                //
                case DEPOSIT_TO_USER:
                    String targetRegId = getUserInput("|| Enter Regular User ID to deposit: ");
                    try {
                        BigDecimal depositAmount = new BigDecimal(getUserInput("|| Enter amount to deposit ($): "));
                        sendPacket(new Packet<>(PacketType.DEPOSIT_TO_USER,
                                new common.dto.FinancialDTO(targetRegId, depositAmount), this.brokerId, token));
                        response = receivePacket();
                        System.out.println("|| Response: " + response.getPayload());
                    } catch (NumberFormatException e) {
                        System.out.println("|| Invalid amount format.");
                    }
                    break;

                case VIEW_USER_TRANSACTIONS:
                    String userIdForTx = getUserInput("|| Enter Regular User ID to monitor transactions: ");
                    sendPacket(new Packet<>(PacketType.BROKER_VIEW_TRANSACTIONS, userIdForTx, this.brokerId, token));
                    Packet<?> rawTxResponse = receivePacket();
                    if (rawTxResponse.getType() == PacketType.ERROR) {
                        System.out.println("|| Error: " + rawTxResponse.getPayload());
                    } else if (rawTxResponse.getPayload() instanceof java.util.ArrayList) {
                        @SuppressWarnings("unchecked")
                        java.util.ArrayList<common.dto.TransactionDTO> transactions = (java.util.ArrayList<common.dto.TransactionDTO>) rawTxResponse
                                .getPayload();
                        if (transactions.isEmpty())
                            System.out.println("|| No transactions found for this user.");
                        else {
                            for (common.dto.TransactionDTO tx : transactions) {
                                System.out.printf("|| %-20s | %-6s | %-10s | %-10d | %-12.2f\n",
                                        tx.getTimestamp(), tx.getType(), tx.getStockSymbol(), tx.getQuantity(),
                                        tx.getPrice());
                            }
                        }
                    }
                    break;
                //

                case VIEW_REGULAR_USERS:
                    sendPacket(new Packet<>(PacketType.BROKER_VIEW_REGULAR_USERS, null, this.brokerId, token));
                    Packet<?> rawUsersResponse = receivePacket();

                    if (rawUsersResponse.getType() == PacketType.ERROR) {
                        System.out.println("|| Error: " + rawUsersResponse.getPayload());
                    } else if (rawUsersResponse.getPayload() instanceof java.util.ArrayList) {
                        @SuppressWarnings("unchecked")
                        java.util.ArrayList<common.dto.UserDTO> users = (java.util.ArrayList<common.dto.UserDTO>) rawUsersResponse
                                .getPayload();

                        System.out
                                .println("\n|| =========================== REGULAR USERS ===========================");
                        System.out.printf("|| %-12s | %-12s | %-15s | %-10s | %-8s\n", "National ID", "Name",
                                "Last Name", "Role", "Status");
                        System.out.println("|| --------------------------------------------------------------------");

                        if (users.isEmpty()) {
                            System.out.println("|| No regular users found in the system.");
                        } else {
                            for (common.dto.UserDTO user : users) {
                                String status = user.isBanned() ? "BANNED" : "ACTIVE";
                                System.out.printf("|| %-12s | %-12s | %-15s | %-10s | %-8s\n",
                                        user.getNationalId(), user.getName(), user.getLastName(), user.getRole(),
                                        status);
                            }
                        }
                        System.out.println("|| ====================================================================\n");
                    }
                    break;

                case LOGOUT:
                    sendPacket(new Packet<>(PacketType.LOGOUT, null, this.brokerId, token));
                    response = (Packet<String>) receivePacket();
                    System.out.println("|| Response from server logout: " + response.getPayload());
                    break;

                default:
                    break;
            }
        } catch (NumberFormatException e) {
            System.out.println("|| Invalid choice. Please enter a number between 1 and 14.");
            getRequest();
            return;
        }

        if (request != BrokerRequsetType.LOGOUT) {
            getRequest();
            return;
        } else {
            System.out.println("Broker logged out successfully.");
            try {
                socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public String getUserInput(String prompt) {
        System.out.printf("|| %-25s", prompt);
        return scanner.nextLine();
    }

    public void sendToServer(String nationalId, String password) {
        Packet<String> packet = new Packet<>(PacketType.BROKER_AUTH, nationalId + ":" + password, "BrokerUserApp");
        sendPacket(packet);
    }

    public void sendPacket(Packet<?> packet) {
        try {
            out.writeObject(packet);
            out.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public Packet<?> receivePacket() {
        try {
            return (Packet<?>) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }
}