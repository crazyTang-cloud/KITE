    public void addSubjectPrefix(String subjectPrefix) throws MessagingException {
        String newSubject = prefixSubject(message, subjectPrefix);
        replaceSubject(message, newSubject);
    }