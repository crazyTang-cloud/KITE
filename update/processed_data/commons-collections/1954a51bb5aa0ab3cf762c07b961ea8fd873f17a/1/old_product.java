    public boolean removeMapping(K key, V item) {
        boolean result = false;
        final Collection<V> col = getMap().get(key);
        if (col == null) {
            return false;
        }
        result = col.remove(item);
        if (!result) {
            return false;
        }
        if (col.isEmpty()) {
            remove(key);
        }
        return true;
    }