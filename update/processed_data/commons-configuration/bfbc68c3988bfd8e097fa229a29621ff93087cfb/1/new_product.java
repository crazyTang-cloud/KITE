    public List<SubnodeConfiguration> configurationsAt(String key)
    {
        List<ConfigurationNode> nodes = fetchNodeList(key);
        List<SubnodeConfiguration> configs = new ArrayList<SubnodeConfiguration>(nodes.size());
        for (ConfigurationNode node : nodes)
        {
            configs.add(createSubnodeConfiguration(node));
        }
        return configs;
    }