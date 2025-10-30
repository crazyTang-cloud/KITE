    public void testAnd_object_nullElementInput() {
        assertThrows(IllegalArgumentException.class, () -> BooleanUtils.and(new Boolean[] {null}));
    }