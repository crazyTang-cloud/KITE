    public void testGetRootNodeFromConstructor()
    {
        InMemoryNodeModel model = new InMemoryNodeModel(rootAuthorsTree);
        assertSame("Wrong root node", rootAuthorsTree, model.getRootNode());
    }