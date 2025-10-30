    public boolean containsValue(final Object value) {
        final Set<Map.Entry<K, Collection<V>>> pairs = getMap().entrySet();
        if (pairs != null) {
            for (final Map.Entry<K, Collection<V>> entry : pairs) {
                if (entry.getValue().contains(value)) {
                    return true;
                }
            }
        }
        return false;
    }