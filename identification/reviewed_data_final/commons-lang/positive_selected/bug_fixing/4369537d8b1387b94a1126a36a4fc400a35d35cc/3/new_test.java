    public void testOr_object_nullElementInput() {
        assertEquals(Boolean.FALSE, BooleanUtils.or(new Boolean[] {null}));
    }