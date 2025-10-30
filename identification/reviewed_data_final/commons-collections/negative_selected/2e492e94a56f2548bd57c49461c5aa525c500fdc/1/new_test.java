    public void applyTest() {
        final MD5Cyclic md5 = new MD5Cyclic();
        final long l1 = 0x8b1a9953c4611296L;
        final long l2 = 0xa827abf8c47804d7L;
        final byte[] buffer = "Hello".getBytes();

        long l = md5.apply(buffer, 0);
        assertEquals(l1, l);
        l = md5.apply(buffer, 1);
        assertEquals(l1 + l2, l);
        l = md5.apply(buffer, 2);
        assertEquals(l1 + l2 + l2, l);
    }