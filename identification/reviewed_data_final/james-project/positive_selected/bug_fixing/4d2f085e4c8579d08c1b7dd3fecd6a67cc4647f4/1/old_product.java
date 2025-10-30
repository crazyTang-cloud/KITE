    List<MailAddress> handleMappings(Mappings mappings, Mail mail, MailAddress recipient, MimeMessage message) throws MessagingException {
        ImmutableList<MailAddress> mailAddresses = mappings.asStream()
            .map(mapping -> mapping.appendDomainIfNone(defaultDomainSupplier))
            .map(Mapping::asMailAddress)
            .flatMap(OptionalUtils::toStream)
            .collect(Guavate.toImmutableList());

        forwardToRemoteAddress(mail, recipient, message, mailAddresses);

        return getLocalAddresses(mailAddresses);
    }