    public Bag<K> keys() {
        return UnmodifiableBag.<K>unmodifiableBag(decorated().keys());
    }