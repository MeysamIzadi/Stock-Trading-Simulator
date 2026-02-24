package client;

public class BrokerUserAppInstance {
    public static void main(String[] args) {
        BrokerUserApp app = new BrokerUserApp();
        app.authenticateBroker();
        app.getRequest();
    }
}
