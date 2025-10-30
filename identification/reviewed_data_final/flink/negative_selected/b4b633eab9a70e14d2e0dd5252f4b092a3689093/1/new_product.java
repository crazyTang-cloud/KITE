	private void writeObject(ObjectOutputStream out) throws IOException {
		out.defaultWriteObject();
		out.writeInt(dataSet.size());
		
		OutputViewDataOutputWrapper outWrapper = new OutputViewDataOutputWrapper();
		outWrapper.setDelegate(out);
		
		for (T element : dataSet){
			serializer.serialize(element, outWrapper);
		}
	}