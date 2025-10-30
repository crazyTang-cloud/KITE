    public void testAppendAsObjectToStringNullPointerException() {
        final ToStringBuilder builder = new ToStringBuilder(1);
        assertThrows(NullPointerException.class, () -> builder.appendAsObjectToString(null));
        builder.toString();
    }