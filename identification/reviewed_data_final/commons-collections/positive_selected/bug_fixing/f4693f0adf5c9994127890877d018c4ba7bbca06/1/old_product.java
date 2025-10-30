    public static <T> FluentIterable<T> of(final Iterable<T> iterable) {
        if (iterable == null) {
            @SuppressWarnings("unchecked")
            final FluentIterable<T> empty = IterableUtils.EMPTY_ITERABLE;
            return empty;
        } else if (iterable instanceof FluentIterable<?>) {
            return (FluentIterable<T>) iterable;
        } else {
            return new FluentIterable<T>(iterable);
        }
    }