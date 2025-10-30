    public SortedSet<E> tailSet(E fromElement) {
        SortedSet<E> sub = decorated().tailSet(fromElement);
        return new UnmodifiableSortedSet<E>(sub);
    }