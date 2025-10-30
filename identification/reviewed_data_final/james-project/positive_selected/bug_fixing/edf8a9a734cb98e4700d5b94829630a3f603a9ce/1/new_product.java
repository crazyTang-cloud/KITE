    public void updateACL(CassandraId cassandraId, MailboxACL.MailboxACLCommand command) throws MailboxException {
        try {
            new FunctionRunnerWithRetry(maxRetry).execute(
                () -> {
                    codeInjector.inject();
                    ResultSet resultSet = getAclWithVersion(cassandraId)
                        .map(aclWithVersion -> aclWithVersion.apply(command))
                        .map(aclWithVersion -> updateStoredACL(cassandraId, aclWithVersion))
                        .orElseGet(() -> insertACL(cassandraId, applyCommandOnEmptyACL(command)));
                    return resultSet.one().getBool(CassandraConstants.LIGHTWEIGHT_TRANSACTION_APPLIED);
                }
            );
        } catch (LightweightTransactionException e) {
            throw new MailboxException("Exception during lightweight transaction", e);
        }
    }