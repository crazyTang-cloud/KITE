        void deleteShouldBeConsistentWhenFailToDeleteMailbox(CassandraCluster cassandra) throws Exception {
            Mailbox inbox = testee.create(inboxPath, UID_VALIDITY);
            CassandraId inboxId = (CassandraId) inbox.getMailboxId();

            cassandra.getConf()
                .registerScenario(fail()
                    .times(TRY_COUNT_BEFORE_FAILURE)
                    .whenQueryStartsWith("DELETE FROM mailbox WHERE id=:id;"));

            doQuietly(() -> testee.delete(inbox));

            SoftAssertions.assertSoftly(Throwing.consumer(softly -> {
                softly.assertThatCode(() -> testee.findMailboxById(inboxId))
                    .doesNotThrowAnyException();
                softly.assertThatCode(() -> testee.findMailboxByPath(inboxPath))
                    .doesNotThrowAnyException();
                softly.assertThat(testee.findMailboxWithPathLike(inboxSearchQuery)
                    .collectList().block())
                    .hasOnlyOneElementSatisfying(searchMailbox -> softly(softly)
                        .assertThat(searchMailbox)
                        .isEqualTo(inbox));
                softly.assertThat(testee.findMailboxWithPathLike(allMailboxesSearchQuery)
                    .collectList().block())
                    .hasOnlyOneElementSatisfying(searchMailbox -> softly(softly)
                        .assertThat(searchMailbox)
                        .isEqualTo(inbox));
            }));
        }