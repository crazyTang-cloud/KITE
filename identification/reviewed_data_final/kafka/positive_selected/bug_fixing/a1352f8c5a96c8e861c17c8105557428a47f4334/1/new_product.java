    public synchronized byte[] get(final Bytes key) {
        validateStoreOpen();
        return getInternal(key.get());
    }