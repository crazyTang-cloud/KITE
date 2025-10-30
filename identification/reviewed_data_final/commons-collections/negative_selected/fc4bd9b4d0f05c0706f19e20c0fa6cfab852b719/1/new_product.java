    public V put(K key, V value) {
        boolean result = false;
        Collection<V> coll = getMap().get(key);
        if (coll == null) {
            coll = createCollection();
            coll.add(value);
            if (coll.size() > 0) {
                // only add if non-zero size to maintain class state
                getMap().put(key, coll);
                result = true; // map definitely changed
            }
        } else {
            result = coll.add(value);
        }
        return result ? value : null;
    }