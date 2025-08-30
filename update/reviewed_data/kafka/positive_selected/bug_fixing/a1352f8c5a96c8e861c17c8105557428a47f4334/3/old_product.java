    public synchronized void put(K key, V value) {
        Objects.requireNonNull(key, "key cannot be null");
        validateStoreOpen();
        byte[] rawKey = serdes.rawKey(key);
        byte[] rawValue = serdes.rawValue(value);
        putInternal(rawKey, rawValue);
    }