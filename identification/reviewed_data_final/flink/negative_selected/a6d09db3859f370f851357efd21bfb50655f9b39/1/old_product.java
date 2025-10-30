	public StreamRecord copy() {
		StreamRecord newRecord= new StreamRecord(numOfFields,numOfTuples);
		newRecord.uid=new StringValue(uid.getValue());
		
		for(Tuple tuple: tupleBatch){
			newRecord.tupleBatch.add(StreamRecord.copyTuple(tuple));
		}
		
		return newRecord;
	}