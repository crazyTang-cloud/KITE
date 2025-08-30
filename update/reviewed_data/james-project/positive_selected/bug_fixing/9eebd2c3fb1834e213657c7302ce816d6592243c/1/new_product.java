    public Optional<String> getReplyTo() {
        String recipients = mailet.getInitParameter("replyTo", mailet.getInitParameter("replyto"));
        if (Strings.isNullOrEmpty(recipients)) {
            return Optional.absent();
        }
        return Optional.of(recipients);
    }