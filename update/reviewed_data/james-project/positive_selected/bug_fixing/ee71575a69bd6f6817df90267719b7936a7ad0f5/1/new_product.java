    public Optional<List<MailKeyDTO>> listMails(MailRepositoryPath path, Offset offset, Limit limit) throws MailRepositoryStore.MailRepositoryStoreException, MessagingException {
        ThrowingFunction<MailRepository, Stream<MailKeyDTO>> list = repository -> list(repository, offset, limit);
        return Optional.of(getRepositories(path)
                .flatMap(Throwing.function(list).sneakyThrow())
                .collect(Guavate.toImmutableList()));
    }