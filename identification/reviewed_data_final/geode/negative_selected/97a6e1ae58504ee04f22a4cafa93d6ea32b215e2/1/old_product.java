  final boolean isWaiting(final Cache cache) {
    // return (isRunning() && !getCache().isClosed());
    return (isRunning() && (cache.getDistributedSystem().isConnected() || cache.isReconnecting()));
  }