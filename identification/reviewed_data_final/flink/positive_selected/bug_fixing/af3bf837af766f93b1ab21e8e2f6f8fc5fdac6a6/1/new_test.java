	public void testSerializeDeserializeV1() throws Exception {
		Random r = new Random(42);
		for (int i = 0; i < 100; ++i) {
			SavepointV1 expected =
					new SavepointV1(i+ 123123, SavepointV1Test.createTaskStates(1 + r.nextInt(64), 1 + r.nextInt(64)));

			SavepointV1Serializer serializer = SavepointV1Serializer.INSTANCE;

			// Serialize
			ByteArrayOutputStreamWithPos baos = new ByteArrayOutputStreamWithPos();
			serializer.serialize(expected, new DataOutputViewStreamWrapper(baos));
			byte[] bytes = baos.toByteArray();

			// Deserialize
			ByteArrayInputStream bais = new ByteArrayInputStream(bytes);
			Savepoint actual = serializer.deserialize(
					new DataInputViewStreamWrapper(bais),
					Thread.currentThread().getContextClassLoader());

			assertEquals(expected, actual);
		}
	}