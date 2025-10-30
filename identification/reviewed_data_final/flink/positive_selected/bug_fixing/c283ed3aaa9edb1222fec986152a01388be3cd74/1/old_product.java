	public JsonNode recordToJson(PactRecord record, JsonNode target) {
		if(this.mapping.size()+1 != record.getNumFields()){
			throw new IllegalStateException("Schema does not match to record!");
		}
		
		if(target == null){
			target = new ObjectNode();
		} else {
			((ObjectNode)target).removeAll();
		}
		
		for(int i=0; i< this.mapping.size(); i++){
			((ObjectNode)target).put(this.mapping.get(i), SopremoUtil.unwrap(record.getField(i, JsonNodeWrapper.class)));
		}
		
		((ObjectNode)target).putAll((ObjectNode)SopremoUtil.unwrap(record.getField(this.mapping.size(), JsonNodeWrapper.class)));	

		
		return target;
	}