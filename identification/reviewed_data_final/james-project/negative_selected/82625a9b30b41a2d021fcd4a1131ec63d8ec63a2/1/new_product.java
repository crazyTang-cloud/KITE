    public void addSubjectPrefix(String subjectPrefix) throws MessagingException {
        String newSubject = prefixSubject(message.getSubject(), subjectPrefix);
        replaceSubject(message, newSubject);
    }