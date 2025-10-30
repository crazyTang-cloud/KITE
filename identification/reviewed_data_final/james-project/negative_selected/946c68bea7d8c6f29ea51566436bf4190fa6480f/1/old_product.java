    public void service(Mail mail) throws MessagingException {
        String repositoryUrl = urlPrefix + mail.getSender().getDomain().asString();
        store(mail, repositoryUrl);
        if (!passThrough) {
            mail.setState(Mail.GHOST);
        }
    }