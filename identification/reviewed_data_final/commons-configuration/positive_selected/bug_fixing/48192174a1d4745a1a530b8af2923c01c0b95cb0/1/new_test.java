    public void testClearTree()
    {
        QueryResult<ImmutableNode> result =
                QueryResult.createNodeResult(NodeStructureHelper.createNode(
                        "test", null));
        List<QueryResult<ImmutableNode>> removed =
                Collections.singletonList(result);
        EasyMock.expect(parentModel.clearTree(KEY, selector, resolver))
                .andReturn(removed);
        EasyMock.replay(parentModel);

        assertSame("Wrong removed elements", removed,
                setUpModel().clearTree(KEY, resolver));
        EasyMock.verify(parentModel);
    }