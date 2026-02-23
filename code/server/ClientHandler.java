package server.core;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.net.SocketException;

import common.Packet;
import server.util.ServerLogger;

public class ClientHandler implements Runnable {
    private final Socket clientSocket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private boolean isRunning;
    private String clientAddress;

    public ClientHandler(Socket socket) {
        this.clientSocket = socket;
        this.isRunning = true;
        this.clientAddress = socket.getRemoteSocketAddress().toString();
    }

    @Override
    public void run() {
        try {
            // ساخت استریم‌ها (همیشه اول out بعد in تا Deadlock رخ ندهد)
            out = new ObjectOutputStream(clientSocket.getOutputStream());
            out.flush();
            in = new ObjectInputStream(clientSocket.getInputStream());

            ServerLogger.info("I/O Streams established for client: " + clientAddress);

            while (isRunning) {
                try {
                    // منتظر ماندن برای دریافت پکت از کلاینت
                    Object receivedObject = in.readObject();

                    // اعتبارسنجی امنیتی: آیا چیزی که فرستاده واقعاً یک پکت است؟
                    if (receivedObject instanceof Packet) {
                        Packet<?> packet = (Packet<?>) receivedObject;
                        ServerLogger
                                .info("Received packet [" + packet.getType() + "] from [" + packet.getSender() + "]");

                        Packet<?> response = server.router.PacketRouter.route(packet);

                        // ارسال پاسخ آماده شده به کلاینت
                        if (response != null) {
                            sendPacket(response);
                        }

                    } else {
                        // هکر یا کلاینت خرابکار یک آبجکت ناشناس فرستاده است!
                        ServerLogger
                                .warning("SECURITY/DATA WARNING: Received unknown object type from " + clientAddress);
                    }

                } catch (EOFException | SocketException e) {
                    // کلاینت به صورت عادی یا ناگهانی قطع شده است
                    ServerLogger.info("Client disconnected: " + clientAddress);
                    break;
                } catch (ClassNotFoundException e) {
                    ServerLogger.warning("Corrupted data received from " + clientAddress + " - Class not found.");
                } catch (Exception e) {
                    ServerLogger.severe("Unexpected error while reading from " + clientAddress, e);
                    break; // در خطاهای ناشناخته و شدید، برای امنیت بیشتر ارتباط را قطع می‌کنیم
                }
            }
        } catch (IOException e) {
            ServerLogger.warning("Connection dropped for " + clientAddress + ": " + e.getMessage());
        } finally {
            cleanUp();
        }
    }

    // متد امن برای ارسال پاسخ
    public void sendPacket(Packet<?> packet) {
        try {
            if (out != null && isRunning) {
                out.writeObject(packet);
                out.flush();
                ServerLogger.info("Sent packet [" + packet.getType() + "] to " + clientAddress);
            }
        } catch (IOException e) {
            ServerLogger.warning("Failed to send packet to " + clientAddress + ": " + e.getMessage());
        }
    }

    private void cleanUp() {
        isRunning = false;
        try {
            if (in != null)
                in.close();
            if (out != null)
                out.close();
            if (clientSocket != null && !clientSocket.isClosed())
                clientSocket.close();
            ServerLogger.info("Resources cleaned up successfully for: " + clientAddress);
        } catch (IOException e) {
            ServerLogger.severe("Error during cleanup for " + clientAddress, e);
        }
    }
}