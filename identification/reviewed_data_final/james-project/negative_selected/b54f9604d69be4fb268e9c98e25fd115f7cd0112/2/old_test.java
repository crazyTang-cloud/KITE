    public void updateMessageShouldThrowWhenJsonIsNull() throws InterruptedException {
        testee.updateMessages(Lists.newArrayList(new ElasticSearchIndexer.UpdatedRepresentation("1", null)));
    }