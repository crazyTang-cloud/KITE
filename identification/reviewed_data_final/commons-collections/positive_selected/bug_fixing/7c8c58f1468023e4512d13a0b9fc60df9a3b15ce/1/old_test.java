    protected PredicatedSortedSet<E> makeTestSet() {
        return (PredicatedSortedSet<E>) PredicatedSortedSet.predicatedSortedSet(new TreeSet<E>(), testPredicate);
    }