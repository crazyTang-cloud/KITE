    public void testTransformNull() throws Exception {
        DefaultTransformer t = new DefaultTransformer();
        try {
            t.transform(null);
            fail("Expecting NullArgumentException");
        } catch (NullArgumentException e) {
            // expected
        }
    }