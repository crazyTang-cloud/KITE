  Connection getConnection(ConnectionConfiguration config) throws SQLException {
    return manager.getOrCreateDataSource(config).getConnection();
  }