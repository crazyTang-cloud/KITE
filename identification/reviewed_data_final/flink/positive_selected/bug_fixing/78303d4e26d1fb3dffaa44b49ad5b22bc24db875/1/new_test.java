	public void testIsJavaSerializable() throws Exception {
		JobCheckpointingSettings settings = new JobCheckpointingSettings(
			Arrays.asList(new JobVertexID(), new JobVertexID()),
			Arrays.asList(new JobVertexID(), new JobVertexID()),
			Arrays.asList(new JobVertexID(), new JobVertexID()),
			1231231,
			1231,
			112,
			12,
			ExternalizedCheckpointSettings.externalizeCheckpoints(true),
			new SerializedValue<StateBackend>(new MemoryStateBackend()),
			false);

		JobCheckpointingSettings copy = CommonTestUtils.createCopySerializable(settings);
		assertEquals(settings.getVerticesToAcknowledge(), copy.getVerticesToAcknowledge());
		assertEquals(settings.getVerticesToConfirm(), copy.getVerticesToConfirm());
		assertEquals(settings.getVerticesToTrigger(), copy.getVerticesToTrigger());
		assertEquals(settings.getCheckpointInterval(), copy.getCheckpointInterval());
		assertEquals(settings.getCheckpointTimeout(), copy.getCheckpointTimeout());
		assertEquals(settings.getMinPauseBetweenCheckpoints(), copy.getMinPauseBetweenCheckpoints());
		assertEquals(settings.getMaxConcurrentCheckpoints(), copy.getMaxConcurrentCheckpoints());
		assertEquals(settings.getExternalizedCheckpointSettings().externalizeCheckpoints(), copy.getExternalizedCheckpointSettings().externalizeCheckpoints());
		assertEquals(settings.getExternalizedCheckpointSettings().deleteOnCancellation(), copy.getExternalizedCheckpointSettings().deleteOnCancellation());
		assertEquals(settings.isExactlyOnce(), copy.isExactlyOnce());
		assertNotNull(copy.getDefaultStateBackend());
		assertTrue(copy.getDefaultStateBackend().deserializeValue(this.getClass().getClassLoader()).getClass() == MemoryStateBackend.class);
	}