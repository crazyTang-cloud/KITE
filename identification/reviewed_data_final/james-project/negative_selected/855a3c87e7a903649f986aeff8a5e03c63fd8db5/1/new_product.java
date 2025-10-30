    public void service(Mail mail) throws MessagingException {
        mail.setRecipients(FluentIterable.from(mail.getRecipients())
            .transform(this::toLowerCase)
            .toList());
    }