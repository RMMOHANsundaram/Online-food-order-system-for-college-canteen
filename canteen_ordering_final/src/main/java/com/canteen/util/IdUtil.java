package com.canteen.util;

import java.util.Random;

public class IdUtil {
    private static final Random r = new Random();

    // Same logic as original pickupCode()
    public static String pickupCode() {
        int a = 1000 + r.nextInt(9000);
        int b = 1000 + r.nextInt(9000);
        return "PK" + a + b;
    }
}
