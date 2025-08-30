    public static <T> Optional<T> fromGuava(Optional<T> guava) {
        return Optional.ofNullable(guava.orElse(null));
    }