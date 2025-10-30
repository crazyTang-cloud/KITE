  public void testInitWithSecurityManager() {
    properties.setProperty(SECURITY_MANAGER, "org.apache.geode.security.templates.SampleSecurityManager");
    properties.setProperty(SampleSecurityManager.SECURITY_JSON, "org/apache/geode/security/templates/security.json");

    securityService.initSecurity(properties);

    assertTrue(securityService.isIntegratedSecurity());

    assertTrue(securityService.isClientSecurityRequired());
    assertTrue(securityService.isGatewaySecurityRequired());
    assertTrue(securityService.isHttpSecurityRequired());
    assertTrue(securityService.isJmxSecurityRequired());
    assertTrue(securityService.isPeerSecurityRequired());
  }