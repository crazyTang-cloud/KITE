    public void testSortFixture2() {
        DS ds = setUpFixture2();
        assertFalse(ds.s.blockSort(ds.data, FIXTURE2.length - 1));
        assertFixture2Sorted(ds.data);
        assertEquals(1, ds.data.origPtr);
    }