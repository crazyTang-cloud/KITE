    public void testUnmodifiableValues() {
        resetFull();
        Collection<V> values = getMap().values();
        try {
            values.add((V) "four");
            fail();
        } catch (UnsupportedOperationException e) {
        }

        try {
            values.remove("four");
            fail();
        } catch (UnsupportedOperationException e) {
        }

        try {
            values.clear();
            fail();
        } catch (UnsupportedOperationException e) {
        }

        Iterator<V> it = values.iterator();
        try {
            it.remove();
            fail();
        } catch (UnsupportedOperationException e) {
        }
    }