    public Iterator<E> iterator() {
        if (all.isEmpty()) {
            return EmptyIterator.<E>emptyIterator();
        }
        final IteratorChain<E> chain = new IteratorChain<E>();
        for (final Collection<? extends E> item : all) {
            chain.addIterator(item.iterator());
        }
        return chain;
    }