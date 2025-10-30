        public Collection<V> get(final Object key) {
            final Collection<V> collection = decoratedMap.get(key);
            if (collection == null) {
                return null;
            }
            @SuppressWarnings("unchecked")
            final K k = (K) key;
            return wrappedCollection(k);
        }