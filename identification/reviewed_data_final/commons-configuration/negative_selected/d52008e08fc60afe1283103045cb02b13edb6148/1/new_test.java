    public void testClearPropertyNode()
    {
        NodeKeyResolver resolver = EasyMock.createMock(NodeKeyResolver.class);
        InMemoryNodeModel model =
                new InMemoryNodeModel(NodeStructureHelper.ROOT_PERSONAE_TREE);
        final String nodeKey =
                "Ariel/The Tempest/" + NodeStructureHelper.ELEM_ORG_VALUE;
        EasyMock.expect(resolver.resolveKey(model.getRootNode(), KEY, model))
                .andReturn(
                        Collections.singletonList(QueryResult
                                .createNodeResult(nodeForKey(model, nodeKey))));
        EasyMock.replay(resolver);

        model.clearProperty(KEY, resolver);
        ImmutableNode node = nodeForKey(model, nodeKey);
        assertNull("Value not cleared", node.getValue());
    }