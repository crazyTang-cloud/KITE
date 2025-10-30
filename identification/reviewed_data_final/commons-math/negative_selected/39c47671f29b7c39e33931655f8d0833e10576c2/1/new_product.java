    public static int toIntExact(final long n) {
        if (n < Integer.MIN_VALUE ||
            n > Integer.MAX_VALUE) {
            throw new ArithmeticException(OVERFLOW_MSG);
        }
        return (int) n;
    }