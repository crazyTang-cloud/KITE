    public void should_know_last_captured_value() throws Exception {
        //given
        CapturingMatcher<String> m = new CapturingMatcher<String>();

        //when
        m.captureFrom("foo");
        m.captureFrom("bar");

        //then
        assertEquals("bar", m.getLastValue());
    }