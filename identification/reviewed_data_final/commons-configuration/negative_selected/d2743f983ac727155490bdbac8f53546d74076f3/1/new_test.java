    public void testResolveNodeKey()
    {
        List<ImmutableNode> nodes =
                config.resolveNodeKey(config.getRootNode(),
                        "tables.table.name", config.getModel().getNodeHandler());
        assertEquals("Wrong number of nodes",
                NodeStructureHelper.tablesLength(), nodes.size());
        for (int i = 0; i < NodeStructureHelper.tablesLength(); i++)
        {
            assertEquals("Wrong node value at " + i,
                    NodeStructureHelper.table(i), nodes.get(i).getValue());
        }
    }