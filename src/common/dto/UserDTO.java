package common.dto;

import java.io.Serializable;

public class UserDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nationalId;
    private String name;
    private String lastName;
    private String role;
    private boolean isBanned;

    public UserDTO(String nationalId, String name, String lastName, String role, boolean isBanned) {
        this.nationalId = nationalId;
        this.name = name;
        this.lastName = lastName;
        this.role = role;
        this.isBanned = isBanned;
    }

    // Getters
    public String getNationalId() {
        return nationalId;
    }

    public String getName() {
        return name;
    }

    public String getLastName() {
        return lastName;
    }

    public String getRole() {
        return role;
    }

    public boolean isBanned() {
        return isBanned;
    }
}