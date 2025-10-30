    public boolean containsMapping(Object key, Object value) {
        final Collection<V> col = getMap().get(key);
        if (col == null) {
            return false;
        }
        return col.contains(value);
    }