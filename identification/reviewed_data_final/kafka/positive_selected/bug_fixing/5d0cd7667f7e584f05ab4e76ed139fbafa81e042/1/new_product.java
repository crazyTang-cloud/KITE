    public KTable<K, V> through(String topic) {
        return through(null, null, topic);
    }