    public void testGetRemovedNodesModify()
    {
        Collection<String> col = new LinkedList<String>();
        col.add("n1");
        NodeUpdateData<String> data =
                new NodeUpdateData<String>(null, null, col, null);
        data.getRemovedNodes().add("newNode");
    }