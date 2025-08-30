    public MailRepository select(String destinationUrl) throws MailRepositoryStoreException {
        Destination destination = Destination.fromUrl(destinationUrl);
        return Optional.ofNullable(destinationToRepositoryAssociations.get(destination.url))
            .orElseGet(Throwing.supplier(
                () -> createNewMailRepository(destination))
                .sneakyThrow());
    }