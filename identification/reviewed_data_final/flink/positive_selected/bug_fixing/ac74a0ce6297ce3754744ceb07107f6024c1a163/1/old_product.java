	public TypeSerializerConfigSnapshot<T> snapshotConfiguration() {
		// we return the configuration of the actually used serializer here
		return serializer.snapshotConfiguration();
	}