    public void getExpendedDelaysShouldExpandSingleDelays() throws Exception {
        DelaysAndMaxRetry testee = DelaysAndMaxRetry.from(3, "1*1S,1*2S,1*5S");

        assertThat(testee.getExpendedDelays()).containsExactly(1000L, 2000L, 5000L);
    }