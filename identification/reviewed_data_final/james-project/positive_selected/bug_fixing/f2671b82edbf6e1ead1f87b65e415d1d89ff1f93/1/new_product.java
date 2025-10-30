    public Optional<MailAddress> getReplyTo(Mail originalMail) throws MessagingException {
        if (replyTo != null) {
            if (replyTo.equals(SpecialAddress.UNALTERED)) {
                return Optional.absent();
            }
            return Optional.fromNullable(originalMail.getSender());
        }
        return Optional.absent();
    }