	private void testCompares(BlobKey.BlobType blobType) {
		final BlobKey k1 = BlobKey.createKey(blobType, KEY_ARRAY_1, RANDOM_ARRAY_1);
		final BlobKey k2 = BlobKey.createKey(blobType, KEY_ARRAY_1, RANDOM_ARRAY_1);
		final BlobKey k3 = BlobKey.createKey(blobType, KEY_ARRAY_2, RANDOM_ARRAY_1);
		final BlobKey k4 = BlobKey.createKey(blobType, KEY_ARRAY_1, RANDOM_ARRAY_2);
		assertThat(k1.compareTo(k2), is(0));
		assertThat(k2.compareTo(k1), is(0));
		assertThat(k1.compareTo(k3), lessThan(0));
		assertThat(k1.compareTo(k4), lessThan(0));
		assertThat(k3.compareTo(k1), greaterThan(0));
		assertThat(k4.compareTo(k1), greaterThan(0));
	}