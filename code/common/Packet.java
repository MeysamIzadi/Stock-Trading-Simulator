package common;

import java.io.Serializable;

public class Packet<T extends Serializable> implements Serializable {
    private static final long serialVersionUID = 1L;

    private PacketType type;
    private T payload; // این خیلی اوقات Message است
    private long timestamp;
    private String sender; // برای راحتی کار، فرستنده را اینجا هم نگه می‌داریم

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
}