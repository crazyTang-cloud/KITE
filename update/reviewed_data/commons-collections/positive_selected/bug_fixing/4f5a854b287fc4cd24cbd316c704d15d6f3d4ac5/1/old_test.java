    public void testUnmodifiableKeys() {
        resetFull();
        Bag<K> keys = getMap().keys();
        try {
            keys.add((K) "four");
            fail();
        } catch (UnsupportedOperationException e) {
        }

        try {
            keys.remove("four");
            fail();
        } catch (UnsupportedOperationException e) {
        }

        try {
            keys.clear();
            fail();
        } catch (UnsupportedOperationException e) {
        }

        Iterator<K> it = keys.iterator();
        try {
            it.remove();
            fail();
        } catch (UnsupportedOperationException e) {
        }
    }