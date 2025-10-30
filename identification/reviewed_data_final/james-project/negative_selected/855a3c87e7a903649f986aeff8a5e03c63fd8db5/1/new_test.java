    public void serviceShouldHaveNoEffectWhenNoRecipient() throws Exception {
        FakeMail fakeMail = FakeMail.builder()
            .build();

        testee.service(fakeMail);

        assertThat(fakeMail.getRecipients())
            .isEmpty();
    }