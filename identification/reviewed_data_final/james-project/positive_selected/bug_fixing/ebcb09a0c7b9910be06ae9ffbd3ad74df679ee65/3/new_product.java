    public static <T extends QuotaValue<T>> Quota<T> quota(T used, T max) {
        Preconditions.checkNotNull(used);
        return new Quota<>(Optional.of(used), max);
    }