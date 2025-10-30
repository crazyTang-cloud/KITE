    public static void checkOrder(double[] val, int dir, boolean strict) {
        if (dir > 0) {
            checkOrder(val, Order.Direction.INCREASING, strict);
        } else {
            checkOrder(val, Order.Direction.DECREASING, strict);
        }
    }