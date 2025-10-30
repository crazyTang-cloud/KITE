    public void testRegisterEntityId() throws Exception
    {
        URL dtdURL = getClass().getResource("/properties.dtd");
        final String publicId = "http://commons.apache.org/test/properties.dtd";
        conf = new XMLConfiguration();
        load(conf, "testDtd.xml");
        conf.setPublicID(publicId);
        saveTestConfig();
        XMLConfiguration checkConfig = new XMLConfiguration();
        checkConfig.registerEntityId(publicId, dtdURL);
        checkConfig.setValidating(true);
        load(checkConfig, testSaveConf.getAbsolutePath());
        ConfigurationAssert.assertEquals(conf, checkConfig);
    }