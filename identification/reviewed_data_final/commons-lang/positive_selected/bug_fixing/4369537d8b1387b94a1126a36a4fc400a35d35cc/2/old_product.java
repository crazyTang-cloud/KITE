    public static Boolean and(final Boolean... array) {
        ObjectUtils.requireNonEmpty(array, "array");
        try {
            return and(ArrayUtils.toPrimitive(array)) ? Boolean.TRUE : Boolean.FALSE;
        } catch (final NullPointerException ex) {
            throw new IllegalArgumentException("The array must not contain any null elements");
        }
    }