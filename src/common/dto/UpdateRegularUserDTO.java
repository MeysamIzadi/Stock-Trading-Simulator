package common.dto;

import java.io.Serializable;

public class UpdateRegularUserDTO implements Serializable {
    private String nationalId;
    private String newName;
    private String newLastName;
    private String newPassword;
    private String newPostId;

    public UpdateRegularUserDTO(String nationalId, String newName, String newLastName, String newPassword,
            String newPostId) {
        this.nationalId = nationalId;
        this.newName = newName;
        this.newLastName = newLastName;
        this.newPassword = newPassword;
        this.newPostId = newPostId;
    }

    public String getNationalId() {
        return nationalId;
    }

    public String getNewLastName() {
        return newLastName;
    }

    public String getNewName() {
        return newName;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public String getNewPostId() {
        return newPostId;
    }
}
