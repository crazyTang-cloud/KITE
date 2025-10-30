    public void testGetUidProvider() {
        LOG.info("getUidProvider");
        UidProvider<HBaseId> expResult = new HBaseUidProvider(conf);
        HBaseMailboxSessionMapperFactory instance = new HBaseMailboxSessionMapperFactory(conf, expResult, null);
        UidProvider<HBaseId> result = instance.getUidProvider();
        assertEquals(expResult, result);
    }