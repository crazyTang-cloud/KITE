    public MailRepository select(MailRepositoryUrl mailRepositoryUrl) {
        return Optional.ofNullable(destinationToRepositoryAssociations.get(mailRepositoryUrl))
            .orElseGet(Throwing.supplier(
                () -> createNewMailRepository(mailRepositoryUrl))
                .sneakyThrow());
    }