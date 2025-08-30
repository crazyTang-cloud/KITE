    public void connecting(String id, long now, String host, ClientDnsLookup clientDnsLookup) throws UnknownHostException {
        if (nodeState.containsKey(id)) {
            NodeConnectionState connectionState = nodeState.get(id);
            connectionState.lastConnectAttemptMs = now;
            connectionState.state = ConnectionState.CONNECTING;
            connectionState.moveToNextAddress();
        } else {
            nodeState.put(id, new NodeConnectionState(ConnectionState.CONNECTING, now,
                this.reconnectBackoffInitMs, ClientUtils.resolve(host, clientDnsLookup)));
        }
    }