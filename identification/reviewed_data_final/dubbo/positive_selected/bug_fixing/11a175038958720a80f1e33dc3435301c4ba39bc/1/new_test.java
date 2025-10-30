    public void testPublishConfig() {
        String group = "user-service";
        String key = "org.apache.dubbo.service.UserService";
        String app = "test";

        assertTrue(configuration.publishConfig(app, group + "/" + key, "non"));
        assertEquals("non", configuration.getProperties(app, group + "/" + key));
    }