package common;

import java.io.Serializable;

public class Message implements Serializable {
    private String sender;
    private String content;
    private long timestamp;

    public Message(String sender, String content) {
        this.sender = sender == null ? "" : sender;
        this.content = content == null ? "" : content;
        this.timestamp = System.currentTimeMillis();
    }

    public String getSender() { return sender; }
    public String getContent() { return content; }
    public long getTimestamp() { return timestamp; }

    @Override
    public String toString() {
        return "[" + timestamp + "] " + sender + ": " + content;
    }
}
