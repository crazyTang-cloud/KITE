    public Collection<V> get(Object key) {
        return new WrappedCollection(key);
    }