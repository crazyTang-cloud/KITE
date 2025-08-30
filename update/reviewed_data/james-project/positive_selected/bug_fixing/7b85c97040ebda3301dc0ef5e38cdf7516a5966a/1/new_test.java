    public void retrieveACLWhenPresentInBaseShouldReturnCorrespondingACL() throws Exception {
        cassandra.getConf().execute(
            insertInto(CassandraACLTable.TABLE_NAME)
                .value(CassandraACLTable.ID, MAILBOX_ID.asUuid())
                .value(CassandraACLTable.ACL, "{\"entries\":{\"bob\":64}}")
                .value(CassandraACLTable.VERSION, 1)
        );
        assertThat(cassandraACLMapper.getACL().join())
            .isEqualTo(
                SimpleMailboxACL.EMPTY.union(
                    new SimpleMailboxACL.SimpleMailboxACLEntryKey("bob", MailboxACL.NameType.user, false),
                    new SimpleMailboxACL.Rfc4314Rights(SimpleMailboxACL.Rfc4314Rights.r_Read_RIGHT))
            );
    }