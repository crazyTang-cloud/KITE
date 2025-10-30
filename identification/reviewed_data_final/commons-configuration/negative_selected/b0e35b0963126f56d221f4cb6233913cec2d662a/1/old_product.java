    public void addProperty(String key, Iterable<?> values,
            NodeKeyResolver resolver)
    {
        if (valuesNotEmpty(values))
        {
            TreeData currentStructure = structure.get();
            ModelTransaction tx = new ModelTransaction(currentStructure);
            NodeAddData<ImmutableNode> addData =
                    resolver.resolveAddKey(currentStructure.getRoot(), key,
                            this);
            if (addData.isAttribute())
            {
                addAttributeProperty(tx, addData, values);
            }
            else
            {
                addNodeProperty(tx, addData, values);
            }

            // TODO handle concurrency
            structure.set(tx.execute());
        }
    }