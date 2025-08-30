        void createShouldBeConsistentWhenFailToPersistMailbox(CassandraCluster cassandra) {
            cassandra.getConf()
                .registerScenario(fail()
                    .times(10)
                    .whenQueryStartsWith("INSERT INTO mailbox (id,name,uidvalidity,mailboxbase) VALUES (:id,:name,:uidvalidity,:mailboxbase);"));

            doQuietly(() -> testee.create(inboxPath, UID_VALIDITY).block());

            SoftAssertions.assertSoftly(softly -> {
                softly.assertThat(testee.findMailboxByPath(inboxPath).blockOptional())
                    .isEmpty();
                softly.assertThat(testee.findMailboxWithPathLike(inboxSearchQuery)
                    .collectList().block())
                    .isEmpty();
                softly.assertThat(testee.findMailboxWithPathLike(allMailboxesSearchQuery)
                    .collectList().block())
                    .isEmpty();
            });
        }