    public void assertUserCanSendFromShouldNotThrowWhenSenderIsTheConnectedUser() {
        DraftEmailer sender = DraftEmailer
            .builder()
            .name("user")
            .email(USER.asString())
            .build();

        assertThatCode(() -> sut.assertUserCanSendFrom(USER, Optional.of(sender)).block())
            .doesNotThrowAnyException();
    }