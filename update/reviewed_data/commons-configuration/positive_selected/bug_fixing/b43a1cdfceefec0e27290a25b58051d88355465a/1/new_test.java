    public void testSetRootNode()
    {
        ConfigurationNode root = new DefaultConfigurationNode("testNode");
        config.setRootNode(root);
        assertSame("Wrong root node", root, config.getRootNode());
    }