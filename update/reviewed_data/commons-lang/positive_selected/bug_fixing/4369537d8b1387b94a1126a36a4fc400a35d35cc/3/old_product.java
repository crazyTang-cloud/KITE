    public static Boolean or(final Boolean... array) {
        ObjectUtils.requireNonEmpty(array, "array");
        try {
            return or(ArrayUtils.toPrimitive(array)) ? Boolean.TRUE : Boolean.FALSE;
        } catch (final NullPointerException ex) {
            throw new IllegalArgumentException("The array must not contain any null elements");
        }
    }