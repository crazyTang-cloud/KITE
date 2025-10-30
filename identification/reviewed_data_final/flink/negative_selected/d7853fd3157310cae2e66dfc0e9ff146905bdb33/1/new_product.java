	private void writeObject(ObjectOutputStream out) throws IOException {
		out.defaultWriteObject();
		out.writeInt(dataSet.size());
		
		OutputViewObjectOutputStreamWrapper wrapper = new OutputViewObjectOutputStreamWrapper(out);
		for (T element : dataSet){
			serializer.serialize(element, wrapper);
		}
	}