	public void testReconfigureWithDifferentPojoType() throws Exception {
		PojoSerializer<SubTestUserClassB> pojoSerializer1 = (PojoSerializer<SubTestUserClassB>)
			TypeExtractor.getForClass(SubTestUserClassB.class).createSerializer(new ExecutionConfig());

		// snapshot configuration and serialize to bytes
		TypeSerializerConfigSnapshot pojoSerializerConfigSnapshot = pojoSerializer1.snapshotConfiguration();
		byte[] serializedConfig;
		try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
			TypeSerializerConfigSnapshotSerializationUtil.writeSerializerConfigSnapshot(
				new DataOutputViewStreamWrapper(out), pojoSerializerConfigSnapshot, pojoSerializer1);
			serializedConfig = out.toByteArray();
		}

		PojoSerializer<SubTestUserClassA> pojoSerializer2 = (PojoSerializer<SubTestUserClassA>)
			TypeExtractor.getForClass(SubTestUserClassA.class).createSerializer(new ExecutionConfig());

		// read configuration again from bytes
		try(ByteArrayInputStream in = new ByteArrayInputStream(serializedConfig)) {
			pojoSerializerConfigSnapshot = TypeSerializerConfigSnapshotSerializationUtil.readSerializerConfigSnapshot(
				new DataInputViewStreamWrapper(in), Thread.currentThread().getContextClassLoader());
		}

		CompatibilityResult<SubTestUserClassA> compatResult = pojoSerializer2.ensureCompatibility(pojoSerializerConfigSnapshot);
		assertTrue(compatResult.isRequiresMigration());
	}