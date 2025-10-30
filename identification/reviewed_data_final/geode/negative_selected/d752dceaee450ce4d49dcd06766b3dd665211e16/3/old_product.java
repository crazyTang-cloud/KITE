  public void setSerializedOldValue(byte[] serializedOldValue) {
    this.oldValueBytes = serializedOldValue;
    final Object ov;
    if (serializedOldValue != null) {
      ov = CachedDeserializableFactory.create(serializedOldValue, getRegion().getCache());
    } else {
      ov = null;
    }
    retainAndSetOldValue(ov);
  }