    public Collection<Entry<K, V>> entries() {
        return UnmodifiableCollection.<Entry<K, V>>unmodifiableCollection(decorated().entries());
    }