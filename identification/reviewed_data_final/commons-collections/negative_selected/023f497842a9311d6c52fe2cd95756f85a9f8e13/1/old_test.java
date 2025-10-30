    public void testCreateNoRemove() {
        Iterator<Integer> iter = ExtendedIterator.createNoRemove(collectionA.iterator());
        assertThrows(UnsupportedOperationException.class, iter::remove);
    }