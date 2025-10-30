	public CompatibilityResult<T> ensureCompatibility(TypeSerializerConfigSnapshot<?> configSnapshot) {
		if (configSnapshot instanceof AvroSchemaSerializerConfigSnapshot ||
				configSnapshot instanceof AvroSerializerConfigSnapshot) {

			// avro serializer, nice :-)
			checkState(serializer instanceof AvroSerializer,
					"Serializer was changed backwards to PojoSerializer and now encounters AvroSerializer snapshot.");

			return serializer.ensureCompatibility(configSnapshot);
		}
		else if (configSnapshot instanceof PojoSerializerConfigSnapshot) {
			// common previous case
			checkState(SpecificRecordBase.class.isAssignableFrom(type),
					"BackwardsCompatibleAvroSerializer resuming a state serialized " +
							"via a PojoSerializer, but not for an Avro Specific Record");

			final AvroTypeInfo<? extends SpecificRecordBase> typeInfo =
					new AvroTypeInfo<>(type.asSubclass(SpecificRecordBase.class), true);

			@SuppressWarnings("unchecked")
			final TypeSerializer<T> pojoSerializer =
					(TypeSerializer<T>) typeInfo.createPojoSerializer(new ExecutionConfig());
			this.serializer = pojoSerializer;
			return serializer.ensureCompatibility(configSnapshot);
		}
		else if (configSnapshot instanceof KryoRegistrationSerializerConfigSnapshot) {
			// force-kryo old case common previous case
			// we create a new Kryo Serializer with a blank execution config.
			// registrations are anyways picked up from the snapshot.
			serializer = new KryoSerializer<>(type, new ExecutionConfig());
			return serializer.ensureCompatibility(configSnapshot);
		}
		else {
			// completely incompatible type, needs migration
			return CompatibilityResult.requiresMigration();
		}
	}