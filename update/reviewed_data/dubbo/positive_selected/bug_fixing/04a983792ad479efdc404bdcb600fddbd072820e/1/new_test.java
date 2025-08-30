    public void subscribeAppRule() {
        Optional<DynamicConfiguration> before = ApplicationModel.defaultModel().getDefaultModule().getModelEnvironment().getDynamicConfiguration();
        try {
            DynamicConfiguration dynamicConfiguration = mock(DynamicConfiguration.class);

            ApplicationModel.defaultModel().getDefaultModule().getModelEnvironment().setDynamicConfiguration(dynamicConfiguration);

            MeshRuleManager.subscribeAppRule(URL.valueOf(""), "test");

            ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
            Mockito.verify(dynamicConfiguration).getConfig(captor.capture(), anyString(), anyLong());

            String result = captor.getValue();

            assertEquals("test.MESHAPPRULE", result);
        } finally {
            ApplicationModel.defaultModel().getDefaultModule().getModelEnvironment().setDynamicConfiguration(before.orElse(null));
        }


    }