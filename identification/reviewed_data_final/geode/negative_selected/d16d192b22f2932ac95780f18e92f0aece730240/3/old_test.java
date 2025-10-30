  public void testGetClasspath() {
    assertEquals(System.getProperty("java.class.path"),
        getLauncherLifecycleCommands().getClasspath(null));
  }