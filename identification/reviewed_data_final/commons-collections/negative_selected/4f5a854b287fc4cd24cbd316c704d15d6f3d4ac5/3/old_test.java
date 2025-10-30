    public void testUnmodifiableEntries() {
        resetFull();
        Collection<Entry<K, V>> entries = getMap().entries();
        try {
            entries.clear();
            fail();
        } catch (UnsupportedOperationException e) {
        }

        Iterator<Entry<K, V>> it = entries.iterator();
        Entry<K, V> entry = it.next();
        try {
            it.remove();
            fail();
        } catch (UnsupportedOperationException e) {
        }

        try {
            entry.setValue((V) "three");
            fail();
        } catch (UnsupportedOperationException e) {
        }
    }