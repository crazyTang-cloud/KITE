	static BlobKey createKey(BlobType type, byte[] key, byte[] random) {
		if (type == PERMANENT_BLOB) {
			return new PermanentBlobKey(key, random);
		} else {
			return new TransientBlobKey(key, random);
		}
	}