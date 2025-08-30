    public void deleteAllShouldNotPropagateExceptionWhenExceptionOccurs() {
        //Given
        doThrow(RuntimeException.class)
            .when(elasticSearchIndexer).deleteAllMatchingQuery(any());

        //Then
        assertThatThrownBy(() -> testee.deleteAll(session, mailbox)).isInstanceOf(RuntimeException.class);
    }