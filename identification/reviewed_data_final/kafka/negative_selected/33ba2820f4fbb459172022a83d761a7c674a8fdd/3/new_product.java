    public void put(final Bytes key,
                    final byte[] value) {
        wrapped().put(key, value);
        log(key, value);
    }