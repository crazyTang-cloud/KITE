    public void subscribeAppRule() {
        Optional<DynamicConfiguration> before = ApplicationModel.defaultModel().getApplicationEnvironment().getDynamicConfiguration();
        try {
            DynamicConfiguration dynamicConfiguration = mock(DynamicConfiguration.class);

            ApplicationModel.defaultModel().getApplicationEnvironment().setDynamicConfiguration(dynamicConfiguration);

            MeshRuleManager.subscribeAppRule("test");

            ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
            Mockito.verify(dynamicConfiguration).getConfig(captor.capture(), anyString(), anyLong());

            String result = captor.getValue();

            assertEquals("test.MESHAPPRULE", result);
        } finally {
            ApplicationModel.defaultModel().getApplicationEnvironment().setDynamicConfiguration(before.orElse(null));
        }


    }