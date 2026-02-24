package common.dto;

import java.io.Serializable;
import java.math.BigDecimal;

public class AddRegularUserDTO implements Serializable {
    private String nationalId;
    private String name;
    private String lastName;
    private String password;
    private String postId;
    private BigDecimal initialBalance;

    public AddRegularUserDTO(String nationalId, String name, String lastName, String password, String postId,
                             BigDecimal initialBalance) {
        this.nationalId = nationalId;
        this.name = name;
        this.lastName = lastName;
        this.password = password;
        this.postId = postId;
        this.initialBalance = initialBalance;
    }

    public String getNationalId() {
        return nationalId;
    }

    public String getLastName() {
        return lastName;
    }

    public String getName() {
        return name;
    }

    public String getPassword() {
        return password;
    }

    public String getPostId() {
        return postId;
    }

    public BigDecimal getInitialBalance() {
        return initialBalance;
    }
}
