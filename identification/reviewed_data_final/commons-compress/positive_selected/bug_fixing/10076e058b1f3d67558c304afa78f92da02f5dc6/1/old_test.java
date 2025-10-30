    public void parsePAX01SparseHeadersRejectsOddNumberOfEntries() {
        thrown.expect(RuntimeException.class);
        thrown.expectMessage(startsWith("Corrupted TAR archive"));
        final String map = "0,10,20,0,20";
        TarUtils.parsePAX01SparseHeaders(map);
    }