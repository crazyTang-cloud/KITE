    public void should_scream_when_nothing_yet_captured() throws Exception {
        //given
        CapturingMatcher<String> m = new CapturingMatcher<String>();

        try {
            //when
            m.getLastValue();
            //then
            fail();
        } catch (MockitoException e) {}
    }