    public void testIntersectSame() throws MessagingException {
        setupChild("RecipientIsRegex=test@james.apache.org");
        setupChild("RecipientIsRegex=test@james.apache.org");

        Collection<MailAddress> matchedRecipients = matcher.match(mockedMail);

        assertNotNull(matchedRecipients);
        assertEquals(0, matchedRecipients.size());
    }