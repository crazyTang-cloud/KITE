    public void testRemoveAttributeNotExisting()
    {
        final ImmutableNode node = createDefaultNode(VALUE);
        assertSame("Got different instance", node, node.removeAttribute(ATTR));
    }