    public void deleteAllShouldNotPropagateExceptionWhenExceptionOccurs() throws Exception {
        //Given
        Mailbox mailbox = mock(Mailbox.class);
        when(mailbox.getMailboxId())
            .thenReturn(MAILBOX_ID);
   
        doThrow(RuntimeException.class)
            .when(elasticSearchIndexer).deleteAllMatchingQuery(QueryBuilders.termQuery("mailboxId", "12"));

        //When
        testee.deleteAll(session, mailbox);
        
        //Then
        //No Exception
    }