package server.model;

import java.util.concurrent.atomic.AtomicBoolean;

public class MarketStatus {
    // بازار در ابتدا بسته است
    private static AtomicBoolean isOpen = new AtomicBoolean(false);

    public static boolean isOpen() {
        return isOpen.get();
    }

    public static void setOpen(boolean state) {
        isOpen.set(state);
    }
}