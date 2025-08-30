    public void testIsSortedNullComparator() {
        assertThrows(NullPointerException.class, () -> ArrayUtils.isSorted(null, null));
    }