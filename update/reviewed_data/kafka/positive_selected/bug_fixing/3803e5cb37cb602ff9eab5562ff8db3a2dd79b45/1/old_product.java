    public synchronized void offset(SchemaAndValue partition, SchemaAndValue offset) {
        data.put(partition, offset);
    }