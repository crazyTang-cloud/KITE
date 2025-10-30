    public <T> NodeAddData<T> prepareAdd(T root, String key, NodeHandler<T> handler)
    {
        DefaultConfigurationKey.KeyIterator it = new DefaultConfigurationKey(
                this, key).iterator();
        if (!it.hasNext())
        {
            throw new IllegalArgumentException(
                    "Key for add operation must be defined!");
        }

        T parent = findLastPathNode(it, root, handler);
        List<String> pathNodes = new LinkedList<String>();

        while (it.hasNext())
        {
            if (!it.isPropertyKey())
            {
                throw new IllegalArgumentException(
                        "Invalid key for add operation: " + key
                                + " (Attribute key in the middle.)");
            }
            pathNodes.add(it.currentKey());
            it.next();
        }

        return new NodeAddData<T>(parent, it.currentKey(), !it.isPropertyKey(),
                pathNodes);
    }