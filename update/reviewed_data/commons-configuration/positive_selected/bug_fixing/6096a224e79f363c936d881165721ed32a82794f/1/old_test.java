    public void testGetChangedValuesModify()
    {
        Map<Object, Object> map = new HashMap<Object, Object>();
        map.put("n1", 42);
        NodeUpdateData<Object> data =
                new NodeUpdateData<Object>(map, null, null, null);
        data.getChangedValues().put("n2", 43);
    }