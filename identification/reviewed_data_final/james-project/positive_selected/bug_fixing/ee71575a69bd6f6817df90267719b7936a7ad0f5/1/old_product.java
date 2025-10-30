    public Optional<List<MailKeyDTO>> listMails(MailRepositoryUrl url, Offset offset, Limit limit) throws MailRepositoryStore.MailRepositoryStoreException, MessagingException {
        Optional<MailRepository> mailRepository = mailRepositoryStore.get(url);
        ThrowingFunction<MailRepository, List<MailKeyDTO>> list = repository -> list(repository, offset, limit);
        return mailRepository.map(Throwing.function(list).sneakyThrow());
    }