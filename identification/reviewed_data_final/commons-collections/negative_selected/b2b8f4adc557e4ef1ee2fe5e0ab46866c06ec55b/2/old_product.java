    public boolean put(final K key, final V value) {
        Collection<V> coll = getMap().get(key);
        if (coll == null) {
            coll = createCollection();
            if (coll.add(value)) {
                getMap().put(key, coll);
                return true;
            } else {
                return false;
            }
        } else {
            return coll.add(value);
        }
    }