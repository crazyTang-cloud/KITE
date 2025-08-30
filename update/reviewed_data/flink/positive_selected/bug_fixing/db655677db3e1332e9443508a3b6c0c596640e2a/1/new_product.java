		public void write(DataOutputView out) throws IOException {
			super.write(out);

			try (
				ByteArrayOutputStreamWithPos outWithPos = new ByteArrayOutputStreamWithPos();
				DataOutputViewStreamWrapper outViewWrapper = new DataOutputViewStreamWrapper(outWithPos)) {

				// --- write fields and their serializers, in order

				out.writeInt(fieldToSerializerConfigSnapshot.size());
				for (Map.Entry<String, Tuple2<TypeSerializer<?>, TypeSerializerConfigSnapshot>> entry
						: fieldToSerializerConfigSnapshot.entrySet()) {

					outViewWrapper.writeUTF(entry.getKey());

					out.writeInt(outWithPos.getPosition());
					if (!ignoreTypeSerializerSerialization) {
						TypeSerializerSerializationUtil.writeSerializer(outViewWrapper, entry.getValue().f0);
					}

					out.writeInt(outWithPos.getPosition());
					TypeSerializerConfigSnapshotSerializationUtil.writeSerializerConfigSnapshot(
						outViewWrapper, entry.getValue().f1, entry.getValue().f0);
				}

				// --- write registered subclasses and their serializers, in registration order

				out.writeInt(registeredSubclassesToSerializerConfigSnapshots.size());
				for (Map.Entry<Class<?>, Tuple2<TypeSerializer<?>, TypeSerializerConfigSnapshot>> entry
						: registeredSubclassesToSerializerConfigSnapshots.entrySet()) {

					outViewWrapper.writeUTF(entry.getKey().getName());

					out.writeInt(outWithPos.getPosition());
					if (!ignoreTypeSerializerSerialization) {
						TypeSerializerSerializationUtil.writeSerializer(outViewWrapper, entry.getValue().f0);
					}

					out.writeInt(outWithPos.getPosition());
					TypeSerializerConfigSnapshotSerializationUtil.writeSerializerConfigSnapshot(
						outViewWrapper, entry.getValue().f1, entry.getValue().f0);
				}

				// --- write snapshot of non-registered subclass serializer cache

				out.writeInt(nonRegisteredSubclassesToSerializerConfigSnapshots.size());
				for (Map.Entry<Class<?>, Tuple2<TypeSerializer<?>, TypeSerializerConfigSnapshot>> entry
						: nonRegisteredSubclassesToSerializerConfigSnapshots.entrySet()) {

					outViewWrapper.writeUTF(entry.getKey().getName());

					out.writeInt(outWithPos.getPosition());
					if (!ignoreTypeSerializerSerialization) {
						TypeSerializerSerializationUtil.writeSerializer(outViewWrapper, entry.getValue().f0);
					}

					out.writeInt(outWithPos.getPosition());
					TypeSerializerConfigSnapshotSerializationUtil.writeSerializerConfigSnapshot(
						outViewWrapper, entry.getValue().f1, entry.getValue().f0);
				}

				out.writeInt(outWithPos.getPosition());
				out.write(outWithPos.getBuf(), 0 , outWithPos.getPosition());
			}
		}