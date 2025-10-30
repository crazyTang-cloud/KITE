    public Collection<V> values() {
        return UnmodifiableCollection.<V>unmodifiableCollection(decorated().values());
    }