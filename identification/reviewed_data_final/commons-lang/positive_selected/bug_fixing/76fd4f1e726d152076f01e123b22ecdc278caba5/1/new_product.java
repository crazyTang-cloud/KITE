    public static <T> Typed<T> wrap(final Class<T> type) {
        return TypeUtils.<T> wrap((Type) type);
    }