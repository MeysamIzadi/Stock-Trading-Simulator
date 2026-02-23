package common.dto;

import java.io.Serializable;

public class UpdateBrokerDTO implements Serializable {
    private String brokerId;
    private String brokerName;
    private String brokerLastName;
    private String password;
    private String postId;

    public UpdateBrokerDTO(String brokerId, String brokerName, String brokerLastName, String password, String postId) {
        this.brokerId = brokerId;
        this.brokerName = brokerName;
        this.brokerLastName = brokerLastName;
        this.password = password;
        this.postId = postId;
    }

    public String getBrokerId() {
        return brokerId;
    }

    public String getBrokerName() {
        return brokerName;
    }

    public String getPassword() {
        return password;
    }

    public String getPostId() {
        return postId;
    }

    public String getBrokerLastName() {
        return brokerLastName;
    }

}
