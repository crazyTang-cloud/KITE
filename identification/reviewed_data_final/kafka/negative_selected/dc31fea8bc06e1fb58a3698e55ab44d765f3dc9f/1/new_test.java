    public void testAll() {
        windowStore = createInMemoryWindowStore(context, false);

        long currentTime = 0;
        setCurrentTime(currentTime);
        windowStore.put(1, "one");

        currentTime += windowSize * 10;
        setCurrentTime(currentTime);
        windowStore.put(1, "two");

        currentTime += windowSize * 10;
        setCurrentTime(currentTime);
        windowStore.put(1, "three");

        currentTime += windowSize * 10;
        setCurrentTime(currentTime);
        windowStore.put(2, "four");

        final KeyValueIterator<Windowed<Integer>, String> iterator = windowStore.all();

        assertEquals(windowedPair(1, "one", 0), iterator.next());
        assertEquals(windowedPair(1, "two", windowSize * 10), iterator.next());
        assertEquals(windowedPair(1, "three", windowSize * 20), iterator.next());
        assertEquals(windowedPair(2, "four", windowSize * 30), iterator.next());
        assertFalse(iterator.hasNext());
    }