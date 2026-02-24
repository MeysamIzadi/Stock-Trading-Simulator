package client;

public class RegularUserAppInstance {
    public static void main(String[] args) {
        RegularUserApp app = new RegularUserApp();
        app.authenticate();
        app.getRequest();
    }
}
