    public static <T, R> R apply(final T object, final Function<T, R> function) {
        return function != null ? function.apply(object) : null;
    }