  boolean doNetWrite(CacheEvent event, Set netWriteRecipients,
                     CacheWriter localWriter, int paction)
  throws CacheWriterException, TimeoutException {

    int action = paction;
    this.requestInProgress = true;
    Scope scope = this.region.getScope();
    if (localWriter != null) {
      doLocalWrite(localWriter, event, action);
      this.requestInProgress = false;
      return true;
    }
    if (scope == Scope.LOCAL && (region.getPartitionAttributes() == null)) {
      return false;
    }
    @Released
    CacheEvent listenerEvent = getEventForListener(event);
    try {
    if (action == BEFOREUPDATE && listenerEvent.getOperation().isCreate()) {
      action = BEFORECREATE;
    }
    boolean cacheWrote = netWrite(listenerEvent, action, netWriteRecipients);
    this.requestInProgress = false;
    return cacheWrote;
    } finally {
      if (event != listenerEvent) {
        if (listenerEvent instanceof EntryEventImpl) {
          ((EntryEventImpl) listenerEvent).release();
        }
      }
    }
  }