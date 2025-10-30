    public static <E> PredicatedSortedSet<E> predicatedSortedSet(SortedSet<E> set, Predicate<? super E> predicate) {
        return new PredicatedSortedSet<E>(set, predicate);
    }