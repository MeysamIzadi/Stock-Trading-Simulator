package domain.user;

public class AdminUser extends User {

    public AdminUser(String name, String lastName, String id,
            String pass, String postId, String adress) {
        super(name, lastName, id, pass, postId, adress);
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
