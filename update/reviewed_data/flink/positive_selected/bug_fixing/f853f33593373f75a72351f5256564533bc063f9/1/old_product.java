	static BlobKey createKey(BlobType type, byte[] key) {
		if (type == PERMANENT_BLOB) {
            return new PermanentBlobKey(key);
        } else {
			return new TransientBlobKey(key);
        }
	}