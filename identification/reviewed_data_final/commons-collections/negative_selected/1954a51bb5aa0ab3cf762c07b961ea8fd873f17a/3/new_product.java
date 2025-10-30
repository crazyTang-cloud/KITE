    public boolean containsMapping(Object key, Object value) {
        Collection<V> coll = getMap().get(key);
        return coll != null && coll.contains(value);
    }