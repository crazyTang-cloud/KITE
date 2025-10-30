  public void startCacheServerDoesNothingWhenDefaultServerDisabled() throws Exception {
    Cache cache = mock(Cache.class, "Cache");
    CacheServer cacheServer = mock(CacheServer.class, "CacheServer");
    when(cache.getCacheServers()).thenReturn(Collections.emptyList());
    when(cache.addCacheServer()).thenReturn(cacheServer);
    ServerLauncher launcher = new Builder().setDisableDefaultServer(true).build();

    launcher.startCacheServer(cache);

    verify(cacheServer, times(0)).setBindAddress(anyString());
    verify(cacheServer, times(0)).setPort(anyInt());
    verify(cacheServer, times(0)).start();
  }