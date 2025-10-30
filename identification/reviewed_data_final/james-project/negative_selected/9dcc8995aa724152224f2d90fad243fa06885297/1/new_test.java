    void shouldMatchOnMatchingPattern() throws Exception {
        matcher.init(FakeMatcherConfig.builder()
                .matcherName("SenderIsRegex")
                .condition(".*@.*")
                .build());

        FakeMail fakeMail = FakeMail.builder()
            .sender(SENDER_NAME)
            .recipient(recipient)
            .build();

        assertThat(matcher.match(fakeMail)).containsExactly(recipient);
    }