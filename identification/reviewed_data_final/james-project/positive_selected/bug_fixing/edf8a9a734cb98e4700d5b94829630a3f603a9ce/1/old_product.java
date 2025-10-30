    public void updateACL(MailboxACL.MailboxACLCommand command) throws MailboxException {
        try {
            new FunctionRunnerWithRetry(maxRetry).execute(
                () -> {
                    codeInjector.inject();
                    ResultSet resultSet = getAclWithVersion()
                        .map((x) -> x.apply(command))
                        .map(this::updateStoredACL)
                        .orElseGet(() -> insertACL(applyCommandOnEmptyACL(command)));
                    return resultSet.one().getBool(CassandraConstants.LIGHTWEIGHT_TRANSACTION_APPLIED);
                }
            );
        } catch (LightweightTransactionException e) {
            throw new MailboxException("Exception during lightweight transaction", e);
        }
    }