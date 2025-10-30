    public void testNodeKey()
    {
        ImmutableNode node = root.getChildren().get(0);
        assertEquals("Invalid name for descendant of root", "tables", engine
                .nodeKey(node, "", handler));
        assertEquals("Parent key not respected", "test.tables", engine.nodeKey(
                node, "test", handler));
        assertEquals("Full parent key not taken into account",
                "a.full.parent.key.tables", engine.nodeKey(node,
                "a.full.parent.key", handler));
    }