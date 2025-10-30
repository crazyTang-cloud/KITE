    public void shouldPutIfAbsent() throws Exception {
        final ThreadCache cache = new ThreadCache("testCache", 100000, new MockStreamsMetrics(new Metrics()));
        final Bytes key = Bytes.wrap(new byte[]{10});
        final byte[] value = {30};
        assertNull(cache.putIfAbsent("n", key, dirtyEntry(value)));
        assertArrayEquals(value, cache.putIfAbsent("n", key, dirtyEntry(new byte[]{8})).value);
        assertArrayEquals(value, cache.get("n", key).value);
    }