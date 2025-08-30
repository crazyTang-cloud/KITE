    public void getInLineTypeShouldReturnHeadsValueWhenInlineIsEqualToHeads() throws Exception {
        FakeMailetConfig mailetConfig = new FakeMailetConfig(MAILET_NAME, fakeMailContext);
        mailetConfig.setProperty("inline", "heads");
        redirect.init(mailetConfig);

        assertThat(redirect.getInLineType()).isEqualTo(TypeCode.HEADS);
    }