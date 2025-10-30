    public boolean containsMapping(final Object key, final Object value) {
        Collection<V> coll = getMap().get(key);
        return coll != null && coll.contains(value);
    }