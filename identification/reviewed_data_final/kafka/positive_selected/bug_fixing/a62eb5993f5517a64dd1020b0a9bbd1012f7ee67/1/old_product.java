    public WindowStoreIterator<V> fetch(K key, long timestamp) {
        long timeFrom = Math.max(0L, timestamp - windowBefore);
        long timeTo = Math.max(0L, timestamp + windowAfter);

        long segFrom = segmentId(timeFrom);
        long segTo = segmentId(Math.max(0L, timeTo));

        byte[] binaryFrom = WindowStoreUtil.toBinaryKey(key, timeFrom, 0, serdes);
        byte[] binaryUntil = WindowStoreUtil.toBinaryKey(key, timeTo + 1L, 0, serdes);

        ArrayList<KeyValueIterator<byte[], byte[]>> iterators = new ArrayList<>();

        for (long segmentId = segFrom; segmentId <= segTo; segmentId++) {
            Segment segment = segments[(int) (segmentId % segments.length)];

            if (segment != null && segment.id == segmentId)
                iterators.add(segment.range(binaryFrom, binaryUntil));
        }

        if (iterators.size() > 0) {
            return new RocksDBWindowStoreIterator<>(serdes, iterators.toArray(new KeyValueIterator[iterators.size()]));
        } else {
            return new RocksDBWindowStoreIterator<>(serdes);
        }
    }