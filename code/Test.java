import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;
import java.util.regex.*;
import java.time.Instant;

public class Test {
    public static void main(String[] args) {
        BrokerUser mahnaz = new BrokerUser("Mhanaz", "Izadi", "5658997542",
                "1171954563", "Tehran Street 17sharivar");
        RegularUser meysam = mahnaz.addRegularUser("Meysam", "Izadi", "0025549871");
        System.out.println(meysam.getBalance());

    }

}
