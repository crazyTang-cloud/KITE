    public static <T> Predicate<T> identityPredicate(final T value) {
        return IdentityPredicate.<T>identityPredicate(value);
    }