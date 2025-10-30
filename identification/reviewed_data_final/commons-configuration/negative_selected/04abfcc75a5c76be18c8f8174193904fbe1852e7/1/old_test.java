    public void testQueryNodeExpression()
    {
        final JXPathContext ctx = expectSelect(root);
        final XPathExpressionEngine engine = setUpEngine(ctx);
        final List<QueryResult<ImmutableNode>> result =
                engine.query(root, TEST_KEY, handler);
        assertEquals("Incorrect number of results", 1, result.size());
        assertSame("Wrong result node", root, result.get(0).getNode());
        assertFalse("No node result", result.get(0).isAttributeResult());
    }