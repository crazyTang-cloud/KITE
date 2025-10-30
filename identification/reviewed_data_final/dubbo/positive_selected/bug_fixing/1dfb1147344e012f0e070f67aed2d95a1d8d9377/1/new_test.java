    public void testGetMockObject() {
        Assertions.assertEquals("",
                MockInvoker.getMockObject(ApplicationModel.defaultModel().getExtensionDirector(), "java.lang.String", String.class));

        Assertions.assertThrows(IllegalStateException.class, () -> MockInvoker
                .getMockObject(ApplicationModel.defaultModel().getExtensionDirector(), "true", String.class));
        Assertions.assertThrows(IllegalStateException.class, () -> MockInvoker
                .getMockObject(ApplicationModel.defaultModel().getExtensionDirector(), "default", String.class));
        Assertions.assertThrows(IllegalStateException.class, () -> MockInvoker
                .getMockObject(ApplicationModel.defaultModel().getExtensionDirector(), "java.lang.String", Integer.class));
        Assertions.assertThrows(IllegalStateException.class, () -> MockInvoker
                .getMockObject(ApplicationModel.defaultModel().getExtensionDirector(), "java.io.Serializable", Serializable.class));
    }