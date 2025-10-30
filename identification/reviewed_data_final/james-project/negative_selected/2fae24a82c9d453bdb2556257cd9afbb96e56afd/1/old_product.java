    public Mailbox findMailboxByPath(MailboxPath path) throws MailboxException {
        try {
            return mailboxPathDAO.retrieveId(path)
                .thenCompose(cassandraIdOptional ->
                    cassandraIdOptional
                        .map(CassandraMailboxPathDAO.CassandraIdAndPath::getCassandraId)
                        .map(this::retrieveMailbox)
                        .orElse(CompletableFuture.completedFuture(Optional.empty())))
                .join()
                .orElseThrow(() -> new MailboxNotFoundException(path));
        } catch (CompletionException e) {
            if (e.getCause() instanceof InvalidQueryException) {
                String errorMessage = e.getCause().getMessage();
                if (StringUtils.containsIgnoreCase(errorMessage, VALUES_MAY_NOT_BE_LARGER_THAN_64_K) 
                        || StringUtils.containsIgnoreCase(errorMessage, CLUSTERING_COLUMNS_IS_TOO_LONG)) {
                    throw new TooLongMailboxNameException("too long mailbox name");
                }
                throw new MailboxException("It has error with cassandra storage", e.getCause());
            }
            throw e;
        }
    }