    public void testIsSortedNullComparator() {
        assertThrows(IllegalArgumentException.class, () -> ArrayUtils.isSorted(null, null));
    }