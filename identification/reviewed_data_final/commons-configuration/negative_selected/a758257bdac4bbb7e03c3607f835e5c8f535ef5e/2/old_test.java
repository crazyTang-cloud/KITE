    public void testLoadResources() throws Exception
    {
        configurationFactory.setLocations(new Resource[] {
                new ClassPathResource("testConfigurationFactoryBean.file")
        });
        configurationFactory.setConfigurations(new Configuration[] {
                new BaseConfiguration()
        });
        configurationFactory.afterPropertiesSet();

        final Properties props = configurationFactory.getObject();
        Assert.assertEquals("duke", props.getProperty("java"));
    }