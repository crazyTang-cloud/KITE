    public Mono<Void> update(MailboxSession session, Mailbox mailbox, List<UpdatedFlags> updatedFlagsList) {
        RoutingKey routingKey = routingKeyFactory.from(mailbox.getMailboxId());

        return Flux.fromIterable(updatedFlagsList)
            .map(Throwing.<UpdatedFlags, UpdatedRepresentation>function(
                updatedFlags -> createUpdatedDocumentPartFromUpdatedFlags(mailbox, updatedFlags))
                .sneakyThrow())
            .collect(Guavate.toImmutableList())
            .flatMap(updates -> elasticSearchIndexer.update(updates, routingKey))
            .then();
    }