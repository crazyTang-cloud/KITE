    public void service(Mail mail) throws MessagingException {
        String url = urlPrefix + mail.getSender().getDomain().asString();
        store(mail, url);
        if (!passThrough) {
            mail.setState(Mail.GHOST);
        }
    }