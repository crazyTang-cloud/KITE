    public MailboxACL getACL() {
        ResultSet resultSet = getStoredACLRow();
        if (resultSet.isExhausted()) {
            return SimpleMailboxACL.EMPTY;
        }
        String serializedACL = resultSet.one().getString(CassandraACLTable.ACL);
        return deserializeACL(serializedACL);
    }