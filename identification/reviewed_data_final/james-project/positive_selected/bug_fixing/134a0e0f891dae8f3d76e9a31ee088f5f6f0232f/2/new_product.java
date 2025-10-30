    @VisibleForTesting Mono<Void> assertIsUserOwnerOfMailboxes(List<MailboxId> mailboxIds, MailboxSession session) {
        return allMailboxOwned(mailboxIds, session)
            .handle((allOwned, sink) -> {
                if (!allOwned) {
                    sink.error(new MailboxNotOwnedException());
                }
            });
    }