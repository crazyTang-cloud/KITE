	public void testTypeRegistration() {
		ExecutionConfig conf = new ExecutionConfig();
		Serializers.recursivelyRegisterType(ClassWithNested.class, conf);
		KryoSerializer kryo = new KryoSerializer(String.class, conf); // we create Kryo from another type.

		Assert.assertTrue(kryo.getKryo().getRegistration(FromNested.class).getId() > 0);
		Assert.assertTrue(kryo.getKryo().getRegistration(ClassWithNested.class).getId() > 0);
		Assert.assertTrue(kryo.getKryo().getRegistration(Interval.class).getId() > 0);
		Assert.assertTrue(kryo.getKryo().getRegistration(Interval.class).getSerializer().getClass() == JodaIntervalSerializer.class);
		// check if the generic type from one field is also registered (its very likely that
		// generic types are also used as fields somewhere.
		Assert.assertTrue(kryo.getKryo().getRegistration(FromGeneric.class).getId() > 0);
		Assert.assertTrue(kryo.getKryo().getRegistration(Node.class).getId() > 0);
	}