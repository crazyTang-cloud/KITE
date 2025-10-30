    public void testGetObject() throws Exception
    {
        configurationFactory.setConfigurations(new Configuration[] {
                new BaseConfiguration()
        });
        Assert.assertNull(configurationFactory.getObject());
        configurationFactory.afterPropertiesSet();
        Assert.assertNotNull(configurationFactory.getObject());
    }