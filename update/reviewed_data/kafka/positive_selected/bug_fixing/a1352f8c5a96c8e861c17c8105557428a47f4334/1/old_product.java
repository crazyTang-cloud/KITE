    public synchronized V get(K key) {
        validateStoreOpen();
        byte[] byteValue = getInternal(serdes.rawKey(key));
        return byteValue  == null ? null : serdes.valueFrom(byteValue);
    }