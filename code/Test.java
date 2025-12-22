import java.math.BigDecimal;

public class Test {
    public static void main(String[] args) {
        BigDecimal a = new BigDecimal(2.234);
        BigDecimal b = a.subtract(a);
        System.out.println(b);
    }
}
