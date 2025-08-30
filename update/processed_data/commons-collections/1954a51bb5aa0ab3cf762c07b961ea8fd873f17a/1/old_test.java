    public void testRemove_KeyItem() {
        if (!isRemoveSupported() || !isAddSupported()) {
            return;
        }
        final MultiValuedMap<K, V> map = makeObject();
        map.put((K) "A", (V) "AA");
        map.put((K) "A", (V) "AB");
        map.put((K) "A", (V) "AC");
        assertEquals(false, map.removeMapping((K) "C", (V) "CA"));
        assertEquals(false, map.removeMapping((K) "A", (V) "AD"));
        assertEquals(true, map.removeMapping((K) "A", (V) "AC"));
        assertEquals(true, map.removeMapping((K) "A", (V) "AB"));
        assertEquals(true, map.removeMapping((K) "A", (V) "AA"));
        //assertEquals(new MultiValuedHashMap<K, V>(), map);
    }