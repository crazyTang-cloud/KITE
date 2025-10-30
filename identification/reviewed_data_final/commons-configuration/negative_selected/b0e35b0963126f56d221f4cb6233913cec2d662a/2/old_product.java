    public void clearTree(String key, NodeKeyResolver resolver)
    {
        TreeData currentStructure = structure.get();
        ModelTransaction tx = new ModelTransaction(currentStructure);
        for (QueryResult<ImmutableNode> result : resolver.resolveKey(
                currentStructure.getRoot(), key, this))
        {
            if (result.isAttributeResult())
            {
                tx.addRemoveAttributeOperation(result.getNode(),
                        result.getAttributeName());
            }
            else
            {
                if (result.getNode() == currentStructure.getRoot())
                {
                    // the whole model is to be cleared
                    clear();
                    return;
                }
                tx.addRemoveNodeOperation(
                        currentStructure.getParent(result.getNode()),
                        result.getNode());
            }
        }

        // TODO handle concurrency
        structure.set(tx.execute());
    }