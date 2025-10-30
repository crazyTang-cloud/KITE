  public void initSecurity(Properties securityProps) {
    if (securityProps == null) {
      return;
    }

    String enabledComponentsString = securityProps.getProperty(SECURITY_ENABLED_COMPONENTS);
    if (enabledComponentsString == null) {
      enabledComponentsString = DistributionConfig.DEFAULT_SECURITY_ENABLED_COMPONENTS;
    }

    boolean isClusterSecured = enabledComponentsString.contains(SecurableComponents.ALL) || enabledComponentsString.contains(SecurableComponents.CLUSTER);
    boolean isGatewaySecured = enabledComponentsString.contains(SecurableComponents.ALL) || enabledComponentsString.contains(SecurableComponents.GATEWAY);
    boolean isHttpSecured = enabledComponentsString.contains(SecurableComponents.ALL) || enabledComponentsString.contains(SecurableComponents.HTTP_SERVICE);
    boolean isJmxSecured = enabledComponentsString.contains(SecurableComponents.ALL) || enabledComponentsString.contains(SecurableComponents.JMX);
    boolean isServerSecured = enabledComponentsString.contains(SecurableComponents.ALL) || enabledComponentsString.contains(SecurableComponents.SERVER);

    String shiroConfig = securityProps.getProperty(SECURITY_SHIRO_INIT);
    String securityConfig = securityProps.getProperty(SECURITY_MANAGER);
    String clientAuthenticatorConfig = securityProps.getProperty(SECURITY_CLIENT_AUTHENTICATOR);
    String peerAuthenticatorConfig = securityProps.getProperty(SECURITY_PEER_AUTHENTICATOR);

    if (!StringUtils.isBlank(shiroConfig)) {
      IniSecurityManagerFactory factory = new IniSecurityManagerFactory("classpath:" + shiroConfig);

      // we will need to make sure that shiro uses a case sensitive permission resolver
      Section main = factory.getIni().addSection("main");
      main.put("geodePermissionResolver", "com.gemstone.gemfire.internal.security.shiro.GeodePermissionResolver");
      if (!main.containsKey("iniRealm.permissionResolver")) {
        main.put("iniRealm.permissionResolver", "$geodePermissionResolver");
      }

      org.apache.shiro.mgt.SecurityManager securityManager = factory.getInstance();
      SecurityUtils.setSecurityManager(securityManager);
      isIntegratedSecurity = true;
    }
    // only set up shiro realm if user has implemented SecurityManager
    else if (!StringUtils.isBlank(securityConfig)) {
      securityManager = getObjectOfTypeFromClassName(securityConfig, SecurityManager.class);
      securityManager.init(securityProps);
      Realm realm = new CustomAuthRealm(securityManager);
      org.apache.shiro.mgt.SecurityManager shiroManager = new DefaultSecurityManager(realm);
      SecurityUtils.setSecurityManager(shiroManager);
      isIntegratedSecurity = true;
    }
    else if( !StringUtils.isBlank(clientAuthenticatorConfig)) {
      isClientAuthenticator = true;
    }
    else if (!StringUtils.isBlank(peerAuthenticatorConfig)) {
      isPeerAuthenticator = true;
    }
    else {
      isIntegratedSecurity = false;
      isClientAuthenticator = false;
      isPeerAuthenticator = false;
    }

    isServerSecurityRequired = isClientAuthenticator || (isIntegratedSecurity && isServerSecured);
    isClusterSecurityRequired = isPeerAuthenticator || (isIntegratedSecurity && isClusterSecured);

    isGatewaySecurityRequired = isClientAuthenticator || (isIntegratedSecurity && isGatewaySecured);
    isHttpSecurityRequired = isIntegratedSecurity && isHttpSecured;
    isJmxSecurityRequired = isIntegratedSecurity && isJmxSecured;

    // this initializes the post processor
    String customPostProcessor = securityProps.getProperty(SECURITY_POST_PROCESSOR);
    if( !StringUtils.isBlank(customPostProcessor)) {
      postProcessor = getObjectOfTypeFromClassName(customPostProcessor, PostProcessor.class);
      postProcessor.init(securityProps);
    }
    else{
      postProcessor = null;
    }
  }