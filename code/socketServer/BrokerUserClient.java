package socketServer;

// ----------imports
import java.util.Map;
import java.util.regex.Pattern;

import common.Packet;
import common.PacketType;
import domain.user.BrokerUser;
import domain.user.RegularUser;
import java.util.regex.Matcher;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.HashMap;
import java.util.Scanner;
import java.util.concurrent.BrokenBarrierException;

public class BrokerUserClient extends Thread {

    // class variables
    boolean isLoggedIn = false;
    Socket socket;
    ObjectOutputStream out;
    ObjectInputStream in;
    BrokerUser agent;

    public static Map<CommandComponents, String> inputParser(String inputString) throws IllegalStateException {
        // two important variables that we need later
        String command;
        Map<CommandComponents, String> commandParameters = new HashMap<>();
        // login -username <username> -pass <pass>
        // ------------------------
        inputString = inputString.trim();
        command = inputString.split("\\s+")[0];
        Pattern pattern;
        Matcher matcher;
        commandParameters.put(CommandComponents.COMMAND_TYPE, command);
        switch (command) {
            case "login":
                pattern = Pattern.compile("-username \\d{10}");
                matcher = pattern.matcher(inputString);
                matcher.find();
                commandParameters.put(CommandComponents.USERNAME, matcher.group());
                pattern = Pattern.compile("-pass ((?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&])[A-Za-z\\d@$!%*#?&]{8,})");
                // new password should be minimum eight characters, at least one letter and one
                // digit and one special character
                matcher = pattern.matcher(inputString);
                matcher.find();
                String passwordString = matcher.group(1);
                commandParameters.put(CommandComponents.PASS, passwordString);
                break;
            case "logout":
                break;

            case "addRegualrUser":
                // detect name
                pattern = Pattern.compile("-name (\"[\\w\\s]+\")");
                matcher = pattern.matcher(inputString);
                matcher.find();
                commandParameters.put(CommandComponents.NAME, matcher.group(1));
                // detect lastName
                pattern = Pattern.compile("-lsatName (\"[\\w\\s]+\")");
                matcher = pattern.matcher(inputString);
                matcher.find();
                String lastName = matcher.group(1);
                commandParameters.put(CommandComponents.LASTNAME, lastName);
                // detect id
                pattern = Pattern.compile("-id (\\d{10})");
                matcher = pattern.matcher(inputString);
                matcher.find();
                commandParameters.put(CommandComponents.ID, matcher.group(1));
                // detect balance
                pattern = Pattern.compile("-balance ([\\d\\w]+)");
                matcher = pattern.matcher(inputString);
                matcher.find();
                String balance = matcher.group(1);
                // leter we should check that the balance should be a number
                if (balance == "null") {
                    balance = null;
                }
                commandParameters.put(CommandComponents.BALANCE, balance);
                // detect postId
                pattern = Pattern.compile("-postId (\\d+)");
                matcher = pattern.matcher(inputString);
                matcher.find();
                commandParameters.put(CommandComponents.POST_ID, matcher.group(1));
                break;

            case "changePass":
                pattern = Pattern.compile(
                        "-currentPass (\\S+) -newPass ((?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&])[A-Za-z\\d@$!%*#?&]{8,})");
                // password can be everything except space
                // new passwoird should be minimum eight characters, at least one letter and one
                // number
                matcher = pattern.matcher(inputString);
                matcher.find();
                commandParameters.put(CommandComponents.PASS, matcher.group(1));
                commandParameters.put(CommandComponents.NEW_PASS, matcher.group(2));
                break;

            case "changeUserName":
                pattern = Pattern.compile("-id (\\d{10}) -userNewName ([\\w\\s]+)");
                matcher = pattern.matcher(inputString);
                matcher.find();
                commandParameters.put(CommandComponents.ID, matcher.group(1));
                commandParameters.put(CommandComponents.NEW_USERNAME, matcher.group(2));
                break;
            case "changeName":
                pattern = Pattern.compile("-id (\\d{10}) -newName (\"[\\w\\s]+\")");
                matcher = pattern.matcher(inputString);
                matcher.find();
                commandParameters.put(CommandComponents.ID, matcher.group(1));
                commandParameters.put(CommandComponents.NEW_NAME, matcher.group(2));
                break;
            case "ban":
                pattern = Pattern.compile("-id (\\d{10})");
                matcher = pattern.matcher(inputString);
                matcher.find();
                commandParameters.put(CommandComponents.ID, matcher.group(1));
                break;

            case "unban":
                pattern = Pattern.compile("-id (\\d{10})");
                matcher = pattern.matcher(inputString);
                matcher.find();
                commandParameters.put(CommandComponents.ID, matcher.group(1));
                break;
            default:
                commandParameters.remove(CommandComponents.COMMAND_TYPE);
                commandParameters.put(CommandComponents.COMMAND_TYPE, "unknown");
                break;

        }
        return commandParameters;
    }

    // -------------------Thread--------------------
    public static void main(String args[]) {
        new BrokerUserClient().start();
    }

    public void start() {
        try {
            socket = new Socket("localhost", 1234);

            out = new ObjectOutputStream(socket.getOutputStream());
            in = new ObjectInputStream(socket.getInputStream());

            // listen to server
            new Thread(this::listenToServer).start();

            // input form user
            listneToUserInput();
        } catch (Exception e) {
            // TODO: handle exception
        }
    }

    private void listneToUserInput() {
        try {
            Scanner scanner = new Scanner(System.in);
            String cmd = scanner.nextLine();
            Map<CommandComponents, String> parsedCMD = inputParser(cmd);
            if (parsedCMD.get(CommandComponents.COMMAND_TYPE).equalsIgnoreCase("unknown")) {
                System.out.println("Unknwon command!");
            } else if (!parsedCMD.get(CommandComponents.COMMAND_TYPE).equalsIgnoreCase("login")
                    && isLoggedIn == false) {
                System.out.println("you should first login!");
            } else {
                commandHandler(parsedCMD);
            }
        } catch (IllegalStateException e) {
            System.out.println("your command format is invalid! please try again.");
        } catch (Exception exception) {
            System.out.println(exception);
        }
    }

    private void commandHandler(Map<CommandComponents, String> parsedCMP) {
        Packet<Map<CommandComponents, String>> p;
        switch (parsedCMP.get(CommandComponents.COMMAND_TYPE)) {
            case "login":
                p = new Packet<>(PacketType.LOGIN_REQ, parsedCMP, parsedCMP.get(CommandComponents.USERNAME));
                sendPacket(p);
                break;
            case "addRegualrUser":
                p = new Packet<>(PacketType.ADD_REGULAR_USER_REQ, parsedCMP, agent.getId());

            case "changePass":
                p = new Packet<>(PacketType.CHANGE_PASS, parsedCMP, agent.getId());
                sendPacket(p);
                break;

            case "changeUserName":
                p = new Packet<>(PacketType.CHANGE_USERNAME, parsedCMP, agent.getId());
                sendPacket(p);
                break;
            case "cahngeName":
                p = new Packet<>(PacketType.CHANGE_NAME, parsedCMP, agent.getId());
                sendPacket(p);
                break;
            case "ban":
                p = new Packet<>(PacketType.BAN, parsedCMP, agent.getId());
                sendPacket(p);
                break;
            case "unban":
                p = new Packet<>(PacketType.UNBAN, parsedCMP, agent.getId());
                sendPacket(p);
                break;
            default:
                System.out.println("something is wrong in your command! pleas try again.");
                break;
        }
    }

    private void listenToServer() {
        try {
            Packet<?> packet = (Packet<?>) in.readObject();

            processServerPacket(packet);
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    private void processServerPacket(Packet<?> packet) {
        switch (packet.getType()) {
            case PacketType.LOGIN_RES:
                packet = (Packet<BrokerUser>) packet;
                if (packet.getPayload() != null) {
                    isLoggedIn = true;
                    agent = (BrokerUser) packet.getPayload();
                } else {
                    System.out.println("username or password in incorrect");
                }
                break;
            case PacketType.ADD_REGULAR_USER_RES:
                packet = (Packet<String>) packet;
                System.out.println(packet.getPayload()); // The server say it added or not!
                // for example in message syas that :succesfully User added!
                // The Server should change whats need in files (for example CSV files) #TODO
                //
                break;
            case PacketType.CHANGE_PASS_RES:
                packet = (Packet<String>) packet;
                System.out.println(packet.getPayload());
                // the server respons that password changed succesfully or not! #TODO
                break;
            case PacketType.CHANGE_USERNAME_RES:
                packet = (Packet<String>) packet;
                System.out.println(packet.getPayload());
                break;

            case PacketType.BAN_RES:
                packet = (Packet<String>) packet;
                System.out.println(packet.getPayload());
                break;
            case PacketType.UNBAN_RES:
                packet = (Packet<String>) packet;
                System.out.println(packet.getSender());
                break;
            default:

                break;
        }
    }

    private void sendPacket(Packet<?> p) {
        try {
            out.writeObject(p);
            out.flush();
        } catch (Exception e) {
            System.out.println(e);
        }
    }

}