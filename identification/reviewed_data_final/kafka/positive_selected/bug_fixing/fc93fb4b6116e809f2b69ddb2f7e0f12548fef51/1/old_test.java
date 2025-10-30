    public void testForExceptionDefault() {
        Errors error = Errors.forException(new ApiException());
        assertEquals("forException should default to unknown", Errors.UNKNOWN, error);
    }