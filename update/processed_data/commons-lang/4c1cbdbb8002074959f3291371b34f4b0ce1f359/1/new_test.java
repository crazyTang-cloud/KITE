    public void testApply() {
        assertEquals("foo-bar", Functions.apply(string -> string.concat("-bar"), "foo"));
        assertEquals("foo-bar", Functions.apply(object -> "foo-bar", null));
        assertNull(Functions.apply(null, "foo"));
    }