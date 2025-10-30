    public static <C> boolean matchesAll(final Iterable<C> input, final Predicate<? super C> predicate) {
        return predicate == null ? false : IterableUtils.matchesAll(input, predicate);
    }