	private void writeObject(ObjectOutputStream out) throws IOException {
		out.writeObject(serializer);
		out.writeInt(dataSet.size());
		
		OutputViewDataOutputWrapper outWrapper = new OutputViewDataOutputWrapper();
		outWrapper.setDelegate(out);
		
		for (T element : dataSet){
			serializer.serialize(element, outWrapper);
		}
	}