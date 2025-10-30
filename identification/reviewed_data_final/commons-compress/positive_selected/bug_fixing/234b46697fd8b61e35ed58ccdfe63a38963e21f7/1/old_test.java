    public void testEncodingDeprecated() {
        final ArchiveStreamFactory fac1 = new ArchiveStreamFactory();
        assertNull(fac1.getEntryEncoding());
        fac1.setEntryEncoding(CharsetNames.UTF_8);
        assertEquals(CharsetNames.UTF_8, fac1.getEntryEncoding());
        fac1.setEntryEncoding(CharsetNames.US_ASCII);
        assertEquals(CharsetNames.US_ASCII, fac1.getEntryEncoding());
        final ArchiveStreamFactory fac2 = new ArchiveStreamFactory(CharsetNames.UTF_8);
        assertEquals(CharsetNames.UTF_8, fac2.getEntryEncoding());
        assertThrows(IllegalStateException.class, () -> fac2.setEntryEncoding("US_ASCII"), "Expected IllegalStateException");
    }