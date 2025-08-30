    public void testConfigurationsAt()
    {
        List<HierarchicalConfiguration> lstFlds = config.configurationsAt("tables.table(1).fields.field");
        assertEquals("Wrong size of fields", fields[1].length, lstFlds.size());
        for (int i = 0; i < fields[1].length; i++)
        {
            HierarchicalConfiguration sub = lstFlds.get(i);
            assertEquals("Wrong field at position " + i, fields[1][i], sub
                    .getString("name"));
        }
    }