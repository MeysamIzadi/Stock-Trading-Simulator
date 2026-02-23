package common.dto;

import java.io.Serializable;

public class AuthDTO implements Serializable {
    private String nationalId;
    private String password;

    public AuthDTO(String nationalId, String password) {
        this.nationalId = nationalId;
        this.password = password;
    }

    public String getNationalId() {
        return nationalId;
    }

    public String getPassword() {
        return password;
    }

}
