    public void provides_plugins() throws Exception {
        assertEquals(
                "org.mockito.internal.creation.bytebuddy.InlineByteBuddyMockMaker",
                plugins.getDefaultPluginClass(INLINE_ALIAS));
        assertEquals(InlineByteBuddyMockMaker.class, plugins.getInlineMockMaker().getClass());
        assertEquals(
                "org.mockito.internal.creation.proxy.ProxyMockMaker",
                plugins.getDefaultPluginClass(PROXY_ALIAS));
        assertEquals(
                ByteBuddyMockMaker.class, plugins.getDefaultPlugin(MockMaker.class).getClass());
        assertNotNull(plugins.getDefaultPlugin(InstantiatorProvider.class));
        assertNotNull(plugins.getDefaultPlugin(InstantiatorProvider2.class));
        assertEquals(
                ConsoleMockitoLogger.class,
                plugins.getDefaultPlugin(MockitoLogger.class).getClass());
    }