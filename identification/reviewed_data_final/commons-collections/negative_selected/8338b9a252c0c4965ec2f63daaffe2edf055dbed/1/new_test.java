    public void testListIteratorSet() {
        // override to block
        resetFull();
        ListIterator<E> it = getCollection().listIterator();
        it.next();
        try {
            it.set(null);
            fail();
        } catch (UnsupportedOperationException ex) {}
    }