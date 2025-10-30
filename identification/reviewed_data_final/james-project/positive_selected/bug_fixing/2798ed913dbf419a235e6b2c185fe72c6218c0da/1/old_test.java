    public void scanMailShouldModifyHeadersField() throws Exception {
        MimeMessage mimeMessage = MimeMessageUtil.mimeMessageFromStream(
                ClassLoader.getSystemResourceAsStream("eml/spam.eml"));
        testee.scanMail(mimeMessage);

        assertThat(testee.getHeadersAsAttribute()).isNotEmpty();
    }