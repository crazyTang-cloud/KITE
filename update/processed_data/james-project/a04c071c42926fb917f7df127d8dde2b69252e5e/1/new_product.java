    public Mail build(MetaDataWithContent message, Envelope envelope) throws MessagingException, IOException {
        ImmutableSet<MailAddress> recipients = Sets.union(
            Sets.union(envelope.getTo(), envelope.getCc()),
                envelope.getBcc()).immutableCopy();
        return new MailImpl(message.getMessageId().serialize(),
            envelope.getFrom(), recipients, message.getContent());
    }