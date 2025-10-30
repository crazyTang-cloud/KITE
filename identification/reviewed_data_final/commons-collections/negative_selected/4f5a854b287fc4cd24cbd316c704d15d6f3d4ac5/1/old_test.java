    public void testUnmodifiableKeySet() {
        resetFull();
        Set<K> keySet = getMap().keySet();
        try {
            keySet.add((K) "four");
            fail();
        } catch (UnsupportedOperationException e) {
        }

        try {
            keySet.remove("four");
            fail();
        } catch (UnsupportedOperationException e) {
        }

        try {
            keySet.clear();
            fail();
        } catch (UnsupportedOperationException e) {
        }

        Iterator<K> it = keySet.iterator();
        try {
            it.remove();
            fail();
        } catch (UnsupportedOperationException e) {
        }
    }