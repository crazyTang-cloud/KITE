    public synchronized KeyValueIterator<K, V> range(K from, K to) {
        Objects.requireNonNull(from, "from cannot be null");
        Objects.requireNonNull(to, "to cannot be null");
        validateStoreOpen();

        // query rocksdb
        final RocksDBRangeIterator rocksDBRangeIterator = new RocksDBRangeIterator(name, db.newIterator(), serdes, from, to);
        openIterators.add(rocksDBRangeIterator);

        return rocksDBRangeIterator;
    }