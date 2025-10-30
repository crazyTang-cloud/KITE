    public void testAnd_object_nullElementInput() {
        assertEquals(Boolean.FALSE, BooleanUtils.and(new Boolean[] {null}));
    }