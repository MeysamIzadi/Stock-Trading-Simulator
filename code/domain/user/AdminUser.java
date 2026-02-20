package domain.user;

import java.io.Serializable;

public class AdminUser extends User implements Serializable {

    public AdminUser(String name, String lastName, String id,
            String pass, String postId, String address) {
        super(name, lastName, id, pass, postId, address);
    }

    public void closeMarket() {
        // TODO
    }

    public void openMarket() {
        // TODO
    }

    public void getMarketLog() {
        // TODO
    }

}
