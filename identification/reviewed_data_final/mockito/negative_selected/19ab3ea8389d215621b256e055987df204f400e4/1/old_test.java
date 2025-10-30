    public void may_not_have_any_information() {
        // given
        LoggingListener listener = new LoggingListener(true);

        // expect
        assertEquals("", listener.getStubbingInfo());
    }