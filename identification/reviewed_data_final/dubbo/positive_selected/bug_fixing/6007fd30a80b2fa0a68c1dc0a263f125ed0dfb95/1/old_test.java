    public void parseConfiguratorsAppNoServiceTest() {
        InputStream yamlStream = this.getClass().getResourceAsStream("/AppNoService.yml");
        List<URL> urls = ConfigParser.parseConfigurators(streamToString(yamlStream), "service1");
        Assert.assertNotNull(urls);
        Assert.assertEquals(1, urls.size());
        URL url = urls.get(0);
        Assert.assertEquals("127.0.0.1", url.getAddress());
        Assert.assertEquals("*", url.getServiceInterface());
        Assert.assertEquals(6666, url.getParameter(Constants.TIMEOUT_KEY, 0));
        Assert.assertEquals("random", url.getParameter(Constants.LOADBALANCE_KEY));
        Assert.assertEquals(url.getParameter(Constants.APPLICATION_KEY), "demo-consumer");
    }