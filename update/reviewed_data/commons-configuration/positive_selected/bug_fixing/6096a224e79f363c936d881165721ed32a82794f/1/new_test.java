    public void testGetChangedValuesModify()
    {
        Map<QueryResult<Object>, Object> map =
                new HashMap<QueryResult<Object>, Object>();
        map.put(result("n1"), 42);
        NodeUpdateData<Object> data =
                new NodeUpdateData<Object>(map, null, null, null);
        data.getChangedValues().put(result("n2"), 43);
    }