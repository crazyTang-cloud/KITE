		public void read(DataInputView in) throws IOException {
			super.read(in);

			int numFields = in.readInt();
			int[] fieldSerializerOffsets = new int[numFields * 2];
			for (int i = 0; i < numFields; i++) {
				fieldSerializerOffsets[i * 2] = in.readInt();
				fieldSerializerOffsets[i * 2 + 1] = in.readInt();
			}


			int numRegisteredSubclasses = in.readInt();
			int[] registeredSerializerOffsets = new int[numRegisteredSubclasses * 2];
			for (int i = 0; i < numRegisteredSubclasses; i++) {
				registeredSerializerOffsets[i * 2] = in.readInt();
				registeredSerializerOffsets[i * 2 + 1] = in.readInt();
			}

			int numCachedSubclassSerializers = in.readInt();
			int[] cachedSerializerOffsets = new int[numCachedSubclassSerializers * 2];
			for (int i = 0; i < numCachedSubclassSerializers; i++) {
				cachedSerializerOffsets[i * 2] = in.readInt();
				cachedSerializerOffsets[i * 2 + 1] = in.readInt();
			}

			int totalBytes = in.readInt();
			byte[] buffer = new byte[totalBytes];
			in.readFully(buffer);

			try (
				ByteArrayInputStreamWithPos inWithPos = new ByteArrayInputStreamWithPos(buffer);
				DataInputViewStreamWrapper inViewWrapper = new DataInputViewStreamWrapper(inWithPos)) {

				// --- read fields and their serializers, in order

				this.fieldToSerializerConfigSnapshot = new LinkedHashMap<>(numFields);
				String fieldName;
				TypeSerializer<?> fieldSerializer;
				TypeSerializerConfigSnapshot fieldSerializerConfigSnapshot;
				for (int i = 0; i < numFields; i++) {
					fieldName = inViewWrapper.readUTF();

					inWithPos.setPosition(fieldSerializerOffsets[i * 2]);
					fieldSerializer = TypeSerializerSerializationUtil.tryReadSerializer(inViewWrapper, getUserCodeClassLoader(), true);

					inWithPos.setPosition(fieldSerializerOffsets[i * 2 + 1]);
					fieldSerializerConfigSnapshot = TypeSerializerConfigSnapshotSerializationUtil.readSerializerConfigSnapshot(inViewWrapper, getUserCodeClassLoader());

					fieldToSerializerConfigSnapshot.put(
						fieldName,
						new Tuple2<TypeSerializer<?>, TypeSerializerConfigSnapshot>(fieldSerializer, fieldSerializerConfigSnapshot));
				}

				// --- read registered subclasses and their serializers, in registration order

				this.registeredSubclassesToSerializerConfigSnapshots = new LinkedHashMap<>(numRegisteredSubclasses);
				String registeredSubclassname;
				Class<?> registeredSubclass;
				TypeSerializer<?> registeredSubclassSerializer;
				TypeSerializerConfigSnapshot registeredSubclassSerializerConfigSnapshot;
				for (int i = 0; i < numRegisteredSubclasses; i++) {
					registeredSubclassname = inViewWrapper.readUTF();
					try {
						registeredSubclass = Class.forName(registeredSubclassname, true, getUserCodeClassLoader());
					} catch (ClassNotFoundException e) {
						throw new IOException("Cannot find requested class " + registeredSubclassname + " in classpath.", e);
					}

					inWithPos.setPosition(registeredSerializerOffsets[i * 2]);
					registeredSubclassSerializer = TypeSerializerSerializationUtil.tryReadSerializer(inViewWrapper, getUserCodeClassLoader(), true);

					inWithPos.setPosition(registeredSerializerOffsets[i * 2 + 1]);
					registeredSubclassSerializerConfigSnapshot = TypeSerializerConfigSnapshotSerializationUtil.readSerializerConfigSnapshot(inViewWrapper, getUserCodeClassLoader());

					this.registeredSubclassesToSerializerConfigSnapshots.put(
						registeredSubclass,
						new Tuple2<TypeSerializer<?>, TypeSerializerConfigSnapshot>(registeredSubclassSerializer, registeredSubclassSerializerConfigSnapshot));
				}

				// --- read snapshot of non-registered subclass serializer cache

				this.nonRegisteredSubclassesToSerializerConfigSnapshots = new HashMap<>(numCachedSubclassSerializers);
				String cachedSubclassname;
				Class<?> cachedSubclass;
				TypeSerializer<?> cachedSubclassSerializer;
				TypeSerializerConfigSnapshot cachedSubclassSerializerConfigSnapshot;
				for (int i = 0; i < numCachedSubclassSerializers; i++) {
					cachedSubclassname = inViewWrapper.readUTF();
					try {
						cachedSubclass = Class.forName(cachedSubclassname, true, getUserCodeClassLoader());
					} catch (ClassNotFoundException e) {
						throw new IOException("Cannot find requested class " + cachedSubclassname + " in classpath.", e);
					}

					inWithPos.setPosition(cachedSerializerOffsets[i * 2]);
					cachedSubclassSerializer = TypeSerializerSerializationUtil.tryReadSerializer(inViewWrapper, getUserCodeClassLoader(), true);

					inWithPos.setPosition(cachedSerializerOffsets[i * 2 + 1]);
					cachedSubclassSerializerConfigSnapshot = TypeSerializerConfigSnapshotSerializationUtil.readSerializerConfigSnapshot(inViewWrapper, getUserCodeClassLoader());

					this.nonRegisteredSubclassesToSerializerConfigSnapshots.put(
						cachedSubclass,
						new Tuple2<TypeSerializer<?>, TypeSerializerConfigSnapshot>(cachedSubclassSerializer, cachedSubclassSerializerConfigSnapshot));
				}
			}
		}