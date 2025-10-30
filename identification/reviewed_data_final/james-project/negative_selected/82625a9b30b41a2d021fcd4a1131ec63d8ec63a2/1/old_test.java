    public void addSubjectPrefixShouldAddPrefixToSubjectWhenSubjectIsPresent() throws Exception {
        MimeMessage message = new MimeMessage(Session.getDefaultInstance(new Properties()));
        message.setSubject("subject");

        new MimeMessageModifier(message).addSubjectPrefix("my");

        assertThat(message.getSubject()).isEqualTo("my subject");
    }