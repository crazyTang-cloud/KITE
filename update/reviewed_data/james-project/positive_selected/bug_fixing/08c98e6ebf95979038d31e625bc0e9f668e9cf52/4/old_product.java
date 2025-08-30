    public void update(MailboxSession session, Mailbox mailbox, List<UpdatedFlags> updatedFlagsList) {
        ImmutableList<UpdatedRepresentation> updates = updatedFlagsList.stream()
            .map(Throwing.<UpdatedFlags, UpdatedRepresentation>function(
                updatedFlags -> createUpdatedDocumentPartFromUpdatedFlags(mailbox, updatedFlags))
                .sneakyThrow())
            .collect(Guavate.toImmutableList());

        elasticSearchIndexer
            .update(updates, routingKeyFactory.from(mailbox.getMailboxId()))
            .block();
    }