    public void testClearTree()
    {
        parentModel.clearTree(KEY, selector, resolver);
        EasyMock.replay(parentModel);

        setUpModel().clearTree(KEY, resolver);
        EasyMock.verify(parentModel);
    }