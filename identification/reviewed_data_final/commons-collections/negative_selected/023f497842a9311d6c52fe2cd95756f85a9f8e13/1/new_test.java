    public void testCreateNoRemove() {
        final Iterator<Integer> iter = ExtendedIterator.createNoRemove(collectionA.iterator());
        assertThrows(UnsupportedOperationException.class, iter::remove);
    }