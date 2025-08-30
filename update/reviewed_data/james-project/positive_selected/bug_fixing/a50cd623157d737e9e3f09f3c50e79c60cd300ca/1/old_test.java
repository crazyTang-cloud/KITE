    public void getInitParameterShouldReturnAbsentWhenNull() {
        FakeMailetConfig mailetConfig = FakeMailetConfig.builder()
                .build();
        assertThat(MailetUtil.getInitParameter(mailetConfig, A_PARAMETER)).isAbsent();
    }