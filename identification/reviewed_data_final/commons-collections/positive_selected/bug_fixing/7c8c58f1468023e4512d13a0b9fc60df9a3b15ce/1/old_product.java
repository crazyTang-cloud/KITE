    public static <T> SortedSet<T> predicatedSortedSet(SortedSet<T> set, Predicate<? super T> predicate) {
        return new PredicatedSortedSet<T>(set, predicate);
    }