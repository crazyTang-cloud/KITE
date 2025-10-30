	public void addWriter(RecordWriter<KeyValuePair<K,V>> writer, boolean fwdCopy) {
		this.writers.add(writer);
		if (fwdCopy) {
			this.fwdCopyFlags |= 0x1 << (this.writers.size() - 1);
		}
	}