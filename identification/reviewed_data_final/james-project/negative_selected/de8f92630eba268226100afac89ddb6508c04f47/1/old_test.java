    public void shouldAddHeaderToMime() throws MessagingException {
        FakeMailetConfig mailetConfig = new FakeMailetConfig("Test", FakeMailContext.defaultContext());
        mailetConfig.setProperty("name", "header-name");
        mailetConfig.setProperty("value", "test-value");
        mailet.init(mailetConfig);
        
        MimeMessage mimeMessage = MailUtil.createMimeMessage();
        Mail mail = MailUtil.createMockMail2Recipients(mimeMessage);

        mailet.service(mail);

        assertThat(mail.getMessage().getHeader("header-name")).containsExactly("test-value");
    }