import domain.user.BrokerUser;
import domain.user.RegularUser;

class MyThread implements Runnable {
    @Override
    public void run() {
        for (int i = 0; i < 50; i++) {
            System.out.println("I am MyThread: " + i);
        }
    }

}

public class Test {
    public static void main(String[] args) {
        // BrokerUser mahnaz = new BrokerUser("Mhanaz", "Izadi", "5658997542",
        // "1171954563", "Tehran Street 17sharivar");
        // RegularUser meysam = mahnaz.addRegularUser("Meysam", "Izadi", "0025549871");
        // System.out.println(meysam.getBalance());

        new Thread(new MyThread()).start();

        for (int i = 0; i < 50; i++) {
            System.out.println("I am Main: " + i);
        }
    }

}
