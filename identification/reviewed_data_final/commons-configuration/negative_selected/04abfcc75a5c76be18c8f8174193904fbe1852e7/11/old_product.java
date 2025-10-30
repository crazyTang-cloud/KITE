    public List<ImmutableNode> getChildren(final String name)
    {
        final List<ImmutableNode> list = new ArrayList<>();
        if (name == null)
        {
            return list;
        }
        for (final ImmutableNode node : children)
        {
            if (name.equals(node.getNodeName()))
            {
                list.add(node);
            }
        }
        return list;
    }