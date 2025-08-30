    public void testGetRemovedNodesModify()
    {
        Collection<QueryResult<Object>> col =
                new LinkedList<QueryResult<Object>>();
        col.add(result("n1"));
        NodeUpdateData<Object> data =
                new NodeUpdateData<Object>(null, null, col, null);
        data.getRemovedNodes().add(result("newNode"));
    }