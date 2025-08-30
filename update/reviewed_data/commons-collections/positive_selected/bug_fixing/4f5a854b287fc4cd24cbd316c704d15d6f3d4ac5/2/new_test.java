    public void testPutAll_KeyIterable() {
        if (!isAddSupported()) {
            return;
        }
        final MultiValuedMap<K, V> map = makeObject();
        Collection<V> coll = (Collection<V>) Arrays.asList("X", "Y", "Z");

        assertEquals(true, map.putAll((K) "A", coll));
        assertEquals(3, map.get("A").size());
        assertEquals(true, map.containsMapping("A", "X"));
        assertEquals(true, map.containsMapping("A", "Y"));
        assertEquals(true, map.containsMapping("A", "Z"));

        try {
            map.putAll((K) "A", null);
            fail("expecting NullPointerException");
        } catch (NullPointerException npe) {
            // expected
        }

        assertEquals(3, map.get("A").size());
        assertEquals(true, map.containsMapping("A", "X"));
        assertEquals(true, map.containsMapping("A", "Y"));
        assertEquals(true, map.containsMapping("A", "Z"));

        assertEquals(false, map.putAll((K) "A", new ArrayList<V>()));
        assertEquals(3, map.get("A").size());
        assertEquals(true, map.containsMapping("A", "X"));
        assertEquals(true, map.containsMapping("A", "Y"));
        assertEquals(true, map.containsMapping("A", "Z"));

        coll = (Collection<V>) Arrays.asList("M");
        assertEquals(true, map.putAll((K) "A", coll));
        assertEquals(4, map.get("A").size());
        assertEquals(true, map.containsMapping("A", "X"));
        assertEquals(true, map.containsMapping("A", "Y"));
        assertEquals(true, map.containsMapping("A", "Z"));
        assertEquals(true, map.containsMapping("A", "M"));
    }