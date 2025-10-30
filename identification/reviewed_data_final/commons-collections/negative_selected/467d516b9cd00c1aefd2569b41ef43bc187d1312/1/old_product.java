        public V put(final K key, final V value) {
            if (!inRange(key)) {
                throw new IllegalArgumentException(
                        "Key is out of range: " + key);
            }

            return PatriciaTrie.this.put(key, value);
        }