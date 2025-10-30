    public CompletableFuture<MailboxACL> getACL(CassandraId cassandraId) {
        return  getStoredACLRow(cassandraId).thenApply(resultSet -> {
            if (resultSet.isExhausted()) {
                return SimpleMailboxACL.EMPTY;
            }
            String serializedACL = resultSet.one().getString(CassandraACLTable.ACL);
            return deserializeACL(cassandraId, serializedACL);
        });
    }