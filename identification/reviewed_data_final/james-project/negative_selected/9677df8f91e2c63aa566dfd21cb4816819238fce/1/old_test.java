    public void testAttributeIsNotMatched() throws MessagingException {
        setupAll();
        setMailAttributeValue("notmatched@james.apache.org");

        Collection<MailAddress> matchedRecipients = matcher.match(mockedMail);

        assertNull(matchedRecipients);
    }