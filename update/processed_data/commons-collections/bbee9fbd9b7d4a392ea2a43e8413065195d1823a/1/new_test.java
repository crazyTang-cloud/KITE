    public void testGetBits() {

        final int[] expected = {6, 69, 44, 19, 10, 57, 48, 23, 70, 61, 36, 11, 2, 49, 24, 15, 62};

        final Hasher hasher = builder.with("Hello", StandardCharsets.UTF_8).build();

        final OfInt iter = hasher.iterator(shape);

        for (final int element : expected) {
            assertTrue(iter.hasNext());
            assertEquals(element, iter.nextInt());
        }
        assertFalse(iter.hasNext());
    }