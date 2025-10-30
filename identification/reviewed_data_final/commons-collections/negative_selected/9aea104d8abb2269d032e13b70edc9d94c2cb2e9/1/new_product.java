    public SortedSet<E> tailSet(final E fromElement) {
        final SortedSet<E> sub = decorated().tailSet(fromElement);
        return new UnmodifiableSortedSet<E>(sub);
    }