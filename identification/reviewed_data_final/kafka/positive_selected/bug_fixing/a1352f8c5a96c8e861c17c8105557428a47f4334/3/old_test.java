    public void shouldThrowNullPointerExceptionOnNullPut() {
        subject.init(context, subject);
        try {
            subject.put(null, "someVal");
            fail("Should have thrown NullPointerException on null put()");
        } catch (NullPointerException e) { }
    }