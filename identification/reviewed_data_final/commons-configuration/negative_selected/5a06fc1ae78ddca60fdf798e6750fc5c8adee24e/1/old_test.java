    public void testClearTreeNodes()
    {
        NodeKeyResolver resolver = EasyMock.createMock(NodeKeyResolver.class);
        InMemoryNodeModel model = new InMemoryNodeModel(ROOT_AUTHORS_TREE);
        QueryResult<ImmutableNode> result =
                QueryResult.createNodeResult(nodeForKey(model,
                        "Homer/Ilias/Achilles"));
        EasyMock.expect(resolver.resolveKey(ROOT_AUTHORS_TREE, KEY, model))
                .andReturn(Collections.singletonList(result));
        EasyMock.replay(resolver);

        model.clearTree(KEY, resolver);
        ImmutableNode node = nodeForKey(model, "Homer/Ilias");
        assertEquals("Wrong number of children", 2, node.getChildren().size());
        for (ImmutableNode c : node.getChildren())
        {
            assertNotEquals("Node still found", result.getNode().getNodeName(),
                    c.getNodeName());
        }
    }