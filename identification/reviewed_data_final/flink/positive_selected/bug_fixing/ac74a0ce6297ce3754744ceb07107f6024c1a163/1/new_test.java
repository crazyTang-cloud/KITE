	public void testCompatibilityWithPojoSerializer() throws Exception {

		// retrieve the old config snapshot

		final TypeSerializer<SimpleUser> serializer;
		final TypeSerializerSnapshot<SimpleUser> configSnapshot;

		try (InputStream in = getClass().getClassLoader().getResourceAsStream(SNAPSHOT_RESOURCE)) {
			DataInputViewStreamWrapper inView = new DataInputViewStreamWrapper(in);

			List<Tuple2<TypeSerializer<?>, TypeSerializerSnapshot<?>>> deserialized =
					TypeSerializerSerializationUtil.readSerializersAndConfigsWithResilience(
							inView, getClass().getClassLoader());

			assertEquals(1, deserialized.size());

			@SuppressWarnings("unchecked")
			final TypeSerializer<SimpleUser> typedSerializer = (TypeSerializer<SimpleUser>) deserialized.get(0).f0;

			serializer = typedSerializer;
			configSnapshot = (TypeSerializerSnapshot<SimpleUser>) deserialized.get(0).f1;
		}

		assertNotNull(serializer);
		assertNotNull(configSnapshot);

		assertTrue(serializer instanceof PojoSerializer);
		assertTrue(configSnapshot instanceof PojoSerializer.PojoSerializerConfigSnapshot);

		// sanity check for the test: check that the test data works with the original serializer
		validateDeserialization(serializer);

		// sanity check for the test: check that a PoJoSerializer and the original serializer work together
		assertFalse(serializer.ensureCompatibility(configSnapshot).isRequiresMigration());

		final TypeSerializer<SimpleUser> newSerializer = new AvroTypeInfo<>(SimpleUser.class, true).createSerializer(new ExecutionConfig());
		assertFalse(newSerializer.ensureCompatibility(configSnapshot).isRequiresMigration());

		// deserialize the data and make sure this still works
		validateDeserialization(newSerializer);

		TypeSerializerSnapshot<SimpleUser> nextSnapshot = newSerializer.snapshotConfiguration();
		final TypeSerializer<SimpleUser> nextSerializer = new AvroTypeInfo<>(SimpleUser.class, true).createSerializer(new ExecutionConfig());

		assertFalse(nextSerializer.ensureCompatibility(nextSnapshot).isRequiresMigration());

		// deserialize the data and make sure this still works
		validateDeserialization(nextSerializer);
	}