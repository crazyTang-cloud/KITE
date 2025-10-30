    public void learnAsSpamShouldReturnTrueWhenLearningWorks() throws Exception {
        MimeMessage mimeMessage = MimeMessageUtil.mimeMessageFromStream(
                ClassLoader.getSystemResourceAsStream("spamassassin_db/spam/spam1"));

        boolean result = testee.learnAsSpam(mimeMessage.getInputStream(), "any@james");

        assertThat(result).isTrue();
    }