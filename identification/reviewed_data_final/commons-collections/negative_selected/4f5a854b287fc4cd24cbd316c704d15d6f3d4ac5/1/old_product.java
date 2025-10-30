    public Set<K> keySet() {
        return UnmodifiableSet.<K>unmodifiableSet(decorated().keySet());
    }