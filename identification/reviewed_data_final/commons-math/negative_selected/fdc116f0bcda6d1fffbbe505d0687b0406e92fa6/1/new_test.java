    public void testNextBytesPrecondition1() {
        final int len = 3;
        final byte[] b = new byte[len];
        baseRandomGenerator.nextBytes(b, -1, 1);
    }