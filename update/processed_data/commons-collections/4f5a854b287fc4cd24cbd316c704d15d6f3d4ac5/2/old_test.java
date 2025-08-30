    public void testPutAll_KeyIterable() {
        if (!isAddSupported()) {
            return;
        }
        final MultiValuedMap<K, V> map = makeObject();
        Collection<V> coll = (Collection<V>) Arrays.asList("X", "Y", "Z");

        assertEquals(true, map.putAll((K) "A", coll));
        assertEquals(3, map.get("A").size());
        assertEquals(true, map.containsMapping("A", (V) "X"));
        assertEquals(true, map.containsMapping("A", (V) "Y"));
        assertEquals(true, map.containsMapping("A", (V) "Z"));

        assertEquals(false, map.putAll((K) "A", null));
        assertEquals(3, map.get("A").size());
        assertEquals(true, map.containsMapping("A", (V) "X"));
        assertEquals(true, map.containsMapping("A", (V) "Y"));
        assertEquals(true, map.containsMapping("A", (V) "Z"));

        assertEquals(false, map.putAll((K) "A", new ArrayList<V>()));
        assertEquals(3, map.get("A").size());
        assertEquals(true, map.containsMapping("A", (V) "X"));
        assertEquals(true, map.containsMapping("A", (V) "Y"));
        assertEquals(true, map.containsMapping("A", (V) "Z"));

        coll = (Collection<V>) Arrays.asList("M");
        assertEquals(true, map.putAll((K) "A", coll));
        assertEquals(4, map.get("A").size());
        assertEquals(true, map.containsMapping("A", (V) "X"));
        assertEquals(true, map.containsMapping("A", (V) "Y"));
        assertEquals(true, map.containsMapping("A", (V) "Z"));
        assertEquals(true, map.containsMapping("A", (V) "M"));
    }