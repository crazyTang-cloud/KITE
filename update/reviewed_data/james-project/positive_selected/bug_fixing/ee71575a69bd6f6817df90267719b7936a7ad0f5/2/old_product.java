    public Optional<MimeMessage> retrieveMessage(MailRepositoryUrl url, MailKey mailKey) throws MailRepositoryStore.MailRepositoryStoreException, MessagingException {
        MailRepository mailRepository = getRepository(url);

        return Optional.ofNullable(mailRepository.retrieve(mailKey))
            .map(Throwing.function(Mail::getMessage).sneakyThrow());
    }