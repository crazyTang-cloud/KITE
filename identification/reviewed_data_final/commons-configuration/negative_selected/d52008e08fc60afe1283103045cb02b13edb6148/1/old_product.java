    public void clearProperty(final String key, final NodeKeyResolver resolver)
    {
        updateModel(new TransactionInitializer()
        {
            public boolean initTransaction(ModelTransaction tx)
            {
                List<QueryResult<ImmutableNode>> results =
                        resolver.resolveKey(tx.getCurrentData().getRoot(), key,
                                InMemoryNodeModel.this);
                initializeClearTransaction(tx, results);
                return true;
            }
        });
    }