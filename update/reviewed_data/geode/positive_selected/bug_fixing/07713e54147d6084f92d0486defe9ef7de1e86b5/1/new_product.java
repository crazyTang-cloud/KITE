  public Properties getConnectionProperties() {
    Properties properties = new Properties();
    if (parameters != null) {
      properties.putAll(parameters);
    }
    return properties;
  }