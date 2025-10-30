    public MailAddress getReplyTo(Mail originalMail) throws MessagingException {
        if (replyTo != null) {
            if (replyTo.equals(SpecialAddress.UNALTERED)) {
                return null;
            }
            return originalMail.getSender();
        }
        return null;
    }