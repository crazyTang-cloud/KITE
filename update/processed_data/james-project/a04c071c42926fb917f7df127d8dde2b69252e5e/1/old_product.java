    public Mail build(MetaDataWithContent message, Message jmapMessage) throws MessagingException, IOException {
        MailAddress sender = jmapMessage.getFrom()
                .map(this::emailerToMailAddress)
                .orElseThrow(() -> new RuntimeException("Sender is mandatory"));
        Set<MailAddress> to = emailersToMailAddressSet(jmapMessage.getTo());
        Set<MailAddress> cc = emailersToMailAddressSet(jmapMessage.getCc());
        Set<MailAddress> bcc = emailersToMailAddressSet(jmapMessage.getBcc());
        ImmutableSet<MailAddress> recipients = Sets.union(
                Sets.union(to, cc),
                bcc).immutableCopy();
        return new MailImpl(jmapMessage.getId().serialize(), sender, recipients, message.getContent());
    }