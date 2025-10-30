    public void clearTree(String key, NodeKeyResolver<ImmutableNode> resolver)
    {
        getParentModel().clearTree(key, getSelector(), resolver);
    }