    public List<HierarchicalConfiguration> configurationsAt(String key)
    {
        List<ConfigurationNode> nodes = fetchNodeList(key);
        List<HierarchicalConfiguration> configs = new ArrayList<HierarchicalConfiguration>(nodes.size());
        for (ConfigurationNode node : nodes)
        {
            configs.add(createSubnodeConfiguration(node));
        }
        return configs;
    }