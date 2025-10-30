    public static <T> Predicate<T> nonePredicate(Collection<? extends Predicate<T>> predicates) {
        return NonePredicate.nonePredicate(predicates);
    }