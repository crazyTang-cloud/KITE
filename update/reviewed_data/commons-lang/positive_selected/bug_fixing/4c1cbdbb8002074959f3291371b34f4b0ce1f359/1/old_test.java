    public void testApply() {
        assertEquals("foo-bar", Functions.apply("foo", string -> string.concat("-bar")));
        assertEquals("foo-bar", Functions.apply(null, object -> "foo-bar"));
        assertNull(Functions.apply("foo", null));
    }