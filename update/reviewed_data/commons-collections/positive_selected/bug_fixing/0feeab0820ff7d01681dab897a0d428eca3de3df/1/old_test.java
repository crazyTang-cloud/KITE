    public void testGetBits_WongShape() {

        final Hasher hasher = builder.with("Hello").build();

        try {
            hasher.getBits(new Shape(testFunction, 3, 72, 17));
            fail("Should have thown IllegalArgumentException");
        } catch (final IllegalArgumentException expected) {
            // do nothing
        }
    }