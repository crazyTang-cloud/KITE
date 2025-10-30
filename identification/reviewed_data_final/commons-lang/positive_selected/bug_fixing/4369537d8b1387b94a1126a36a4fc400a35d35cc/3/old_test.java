    public void testOr_object_nullElementInput() {
        assertThrows(IllegalArgumentException.class, () -> BooleanUtils.or(new Boolean[] {null}));
    }