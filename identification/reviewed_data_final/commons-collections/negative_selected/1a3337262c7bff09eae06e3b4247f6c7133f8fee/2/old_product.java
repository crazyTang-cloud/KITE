    public static <T> Predicate<T> uniquePredicate() {
        // must return new instance each time
        return UniquePredicate.<T>uniquePredicate();
    }