  protected String getJmxServiceUrlAsString(final String member) {
    if (!StringUtils.isBlank(member)) {
      ConnectionEndpointConverter converter = new ConnectionEndpointConverter();

      try {
        ConnectionEndpoint connectionEndpoint =
            converter.convertFromText(member, ConnectionEndpoint.class, null);

        return StringUtils.concat("service:jmx:rmi://", connectionEndpoint.getHost(), ":",
            connectionEndpoint.getPort(), "/jndi/rmi://", connectionEndpoint.getHost(), ":",
            connectionEndpoint.getPort(), "/jmxrmi");
      } catch (Exception e) {
        throw new IllegalArgumentException(
            CliStrings.START_JCONSOLE__CONNECT_BY_MEMBER_NAME_ID_ERROR_MESSAGE);
      }
    } else {
      if (isConnectedAndReady()
          && (getGfsh().getOperationInvoker() instanceof JmxOperationInvoker)) {
        JmxOperationInvoker jmxOperationInvoker =
            (JmxOperationInvoker) getGfsh().getOperationInvoker();

        return ObjectUtils.toString(jmxOperationInvoker.getJmxServiceUrl());
      }
    }

    return null;
  }