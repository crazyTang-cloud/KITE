    public void clearTree(final String key, final NodeKeyResolver resolver)
    {
        updateModel(new TransactionInitializer()
        {
            public boolean initTransaction(ModelTransaction tx)
            {
                TreeData currentStructure = tx.getCurrentData();
                for (QueryResult<ImmutableNode> result : resolver
                        .resolveKey(currentStructure.getRoot(), key,
                                InMemoryNodeModel.this))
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
                            return false;
                        }
                        tx.addRemoveNodeOperation(
                                currentStructure.getParent(result.getNode()),
                                result.getNode());
                    }
                }
                return true;
            }
        });
    }