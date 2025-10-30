        public Collection<V> get(final Object key) {
          Collection<V> collection = decoratedMap.get(key);
          if (collection == null) {
            return null;
          }
          @SuppressWarnings("unchecked")
          K k = (K) key;
          return wrappedCollection(k);
        }