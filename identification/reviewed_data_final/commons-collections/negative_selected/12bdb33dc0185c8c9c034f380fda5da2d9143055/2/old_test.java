    public void testWritableMap() {
        final Map<String, String> map = SplitMapUtils.writableMap(transformedMap);
        attemptGetOperation(() -> map.get(null));
        attemptGetOperation(map::entrySet);
        attemptGetOperation(map::keySet);
        attemptGetOperation(map::values);
        attemptGetOperation(map::size);
        attemptGetOperation(map::isEmpty);
        attemptGetOperation(() -> map.containsKey(null));
        attemptGetOperation(() -> map.containsValue(null));
        attemptGetOperation(() -> map.remove(null));

        // equals, hashcode
        final Map<String, String> other = SplitMapUtils.writableMap(transformedMap);
        assertEquals(other, map);
        assertEquals(other.hashCode(), map.hashCode());

        // put
        int sz = backingMap.size();
        assertFalse(backingMap.containsKey("foo"));
        map.put("new", "66");
        assertEquals(++sz, backingMap.size());

        // putAll
        final Map<String, String> more = new HashMap<>();
        more.put("foo", "77");
        more.put("bar", "88");
        more.put("baz", "99");
        map.putAll(more);
        assertEquals(sz + more.size(), backingMap.size());

        // clear
        map.clear();
        assertTrue(backingMap.isEmpty());
        assertSame(map, SplitMapUtils.writableMap((Put<String, String>) map));
    }