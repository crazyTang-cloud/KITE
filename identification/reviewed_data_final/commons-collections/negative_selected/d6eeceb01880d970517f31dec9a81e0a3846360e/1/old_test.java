    public void applyTest() {
        final ObjectsHashIterative obj = new ObjectsHashIterative();

        final byte[] buffer = "Now is the time for all good men to come to the aid of their country"
            .getBytes(StandardCharsets.UTF_8);

        long l = obj.apply(buffer, 0);
        long prev = 0;
        assertEquals(Arrays.deepHashCode(new Object[] {prev, buffer}), l);
        prev += l;
        l = obj.apply(buffer, 1);
        assertEquals(Arrays.deepHashCode(new Object[] {prev, buffer}), l);
        prev += l;
        l = obj.apply(buffer, 2);
        assertEquals(Arrays.deepHashCode(new Object[] {prev, buffer}), l);
    }