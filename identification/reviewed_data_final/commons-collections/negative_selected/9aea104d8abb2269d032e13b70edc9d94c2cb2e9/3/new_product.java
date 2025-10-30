    public static <T> Predicate<T> nonePredicate(final Collection<? extends Predicate<T>> predicates) {
        return NonePredicate.nonePredicate(predicates);
    }