	public void addWriter(RecordWriter<KeyValuePair<K,V>> writer, boolean fwdCopy) {
		this.writers.add(writer);
		if(fwdCopy) this.fwdCopyFlags += Math.pow(2, this.writers.size()-1);
	}