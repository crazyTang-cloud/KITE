    public CompletableFuture<MailboxACL> getACL() {
        return  getStoredACLRow().thenApply(resultSet -> {
            if (resultSet.isExhausted()) {
                return SimpleMailboxACL.EMPTY;
            }
            String serializedACL = resultSet.one().getString(CassandraACLTable.ACL);
            return deserializeACL(serializedACL);
        });
    }