    public JoinGroupRequestData.JoinGroupRequestProtocolSet metadata() {
        configSnapshot = configStorage.snapshot();
        ConnectProtocol.WorkerState workerState = new ConnectProtocol.WorkerState(restUrl, configSnapshot.offset());
        ByteBuffer metadata = ConnectProtocol.serializeMetadata(workerState);
        return new JoinGroupRequestData.JoinGroupRequestProtocolSet(
                Collections.singleton(new JoinGroupRequestData.JoinGroupRequestProtocol()
                        .setName(DEFAULT_SUBPROTOCOL)
                        .setMetadata(metadata.array()))
                        .iterator()
        );
    }