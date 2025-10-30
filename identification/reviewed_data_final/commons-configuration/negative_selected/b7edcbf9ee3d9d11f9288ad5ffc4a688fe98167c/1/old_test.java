    public void testAddChildrenNull()
    {
        ImmutableNode.Builder builder = setUpBuilder();
        builder.addChildren(null);
        ImmutableNode node = builder.create();
        assertTrue("Got children", node.getChildren().isEmpty());
    }