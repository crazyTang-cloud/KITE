    public void testGetChildrenByMissingName()
    {
        final ImmutableNode node = createDefaultNode(VALUE);
        final ImmutableNode child2 =
                new ImmutableNode.Builder().name("child2").create();
        final ImmutableNode node2 = node.addChild(child2);
        checkUpdatedNode(node, node2);
        assertTrue(node2.getChildren("NotFound").isEmpty());
    }