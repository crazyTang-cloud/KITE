    public Collection<V> get(final K key) {
        // TODO: wrap collection based on class type - needed for proper equals
        return new WrappedCollection(key);
    }