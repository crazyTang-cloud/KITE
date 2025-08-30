    public KTable<K, V> through(String topic) {
        return through(topic, null, null);
    }