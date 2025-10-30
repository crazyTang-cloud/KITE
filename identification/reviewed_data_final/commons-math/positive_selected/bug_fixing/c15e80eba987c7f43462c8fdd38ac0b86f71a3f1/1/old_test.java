    public void testTransformNull(){
        DefaultTransformer t = new DefaultTransformer();
        try {
            t.transform(null);
            fail("Expection MathException");
        } catch (MathException e) {
            // expected
        }
    }