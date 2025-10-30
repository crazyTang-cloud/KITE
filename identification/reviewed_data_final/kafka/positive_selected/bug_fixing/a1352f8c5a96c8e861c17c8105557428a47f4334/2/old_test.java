    public void shouldThrowNullPointerExceptionOnRange() {
        subject.init(context, subject);
        try {
            subject.range(null, "2");
            fail("Should have thrown NullPointerException on deleting null key");
        } catch (NullPointerException e) { }
    }