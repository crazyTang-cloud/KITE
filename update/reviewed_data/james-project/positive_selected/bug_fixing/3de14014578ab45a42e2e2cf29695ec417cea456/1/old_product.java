    public static <T> Optional<T> fromGuava(com.google.common.base.Optional<T> guava) {
        return Optional.ofNullable(guava.orNull());
    }