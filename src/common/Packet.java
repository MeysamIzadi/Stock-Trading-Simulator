package common;

import java.io.Serializable;

public class Packet<T> implements Serializable {
    private static final long serialVersionUID = 1L;

    private PacketType type;
    private T payload; // this is message
    private long timestamp;
    private String sender; // store sender
    private String token;

    /**
     * @param sender
     *               if you in loign packet the sender is the user name that client
     *               write in cli!
     * 
     */
    public Packet(PacketType type, T payload, String sender) {
        this.type = type;
        this.payload = payload;
        this.sender = sender;
        this.timestamp = System.currentTimeMillis();
    }

    public Packet(PacketType type, T payload, String sender, String token) {
        this.type = type;
        this.payload = payload;
        this.sender = sender;
        this.timestamp = System.currentTimeMillis();
        this.token = token;
    }

    public PacketType getType() {
        return type;
    }

    public T getPayload() {
        return payload;
    }

    public String getSender() {
        return sender;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public String getToken() {
        return token;
    }
}