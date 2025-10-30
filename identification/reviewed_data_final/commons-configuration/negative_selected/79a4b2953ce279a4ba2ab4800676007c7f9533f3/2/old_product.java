    public ImmutableNode select(ImmutableNode root,
            NodeKeyResolver<ImmutableNode> resolver,
            NodeHandler<ImmutableNode> handler)
    {
        List<ImmutableNode> nodes = new LinkedList<ImmutableNode>();
        Iterator<String> itKeys = nodeKeys.iterator();
        getFilteredResults(root, resolver, handler, itKeys.next(), nodes);

        while (itKeys.hasNext())
        {
            String currentKey = itKeys.next();
            List<ImmutableNode> currentResults =
                    new LinkedList<ImmutableNode>();
            for (ImmutableNode currentRoot : nodes)
            {
                getFilteredResults(currentRoot, resolver, handler, currentKey,
                        currentResults);
            }
            nodes = currentResults;
        }

        return (nodes.size() == 1) ? nodes.get(0) : null;
    }