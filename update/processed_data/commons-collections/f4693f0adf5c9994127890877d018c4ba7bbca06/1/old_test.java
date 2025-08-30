    public void factoryMethodOf() {
        List<Integer> result = FluentIterable.of(1, 2, 3, 4, 5).toList();
        assertEquals(Arrays.asList(1, 2, 3, 4, 5), result);

        result = FluentIterable.of(new Integer[0]).toList();
        assertTrue(result.isEmpty());

        final Iterable<Integer> it = null;
        result = FluentIterable.of(it).toList();
        assertTrue(result.isEmpty());
    }