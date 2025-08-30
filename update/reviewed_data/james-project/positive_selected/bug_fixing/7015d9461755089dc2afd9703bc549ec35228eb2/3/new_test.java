    public void testGetUidProvider() {
        LOG.info("getUidProvider");
        UidProvider expResult = new HBaseUidProvider(conf);
        HBaseMailboxSessionMapperFactory instance = new HBaseMailboxSessionMapperFactory(conf, expResult, null);
        UidProvider result = instance.getUidProvider();
        assertEquals(expResult, result);
    }