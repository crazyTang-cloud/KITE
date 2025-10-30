    public void upgrade(
            final SocketClientConnection conn,
            final HttpHost host,
            final HttpContext context) throws IOException {
        HttpClientContext clientContext = HttpClientContext.adapt(context);
        Lookup<ConnectionSocketFactory> registry = getSocketFactoryRegistry(clientContext);
        ConnectionSocketFactory sf = registry.lookup(host.getSchemeName());
        if (sf == null) {
            sf = PlainSocketFactory.INSTANCE;
        }
        if (!(sf instanceof LayeredConnectionSocketFactory)) {
            throw new IllegalArgumentException
                ("Target scheme (" + host.getSchemeName() + ") must have layered socket factory");
        }
        LayeredConnectionSocketFactory lsf = (LayeredConnectionSocketFactory) sf;
        Socket sock = conn.getSocket();
        try {
            int port = this.schemePortResolver.resolve(host);
            sock = lsf.createLayeredSocket(sock, host.getHostName(), port, context);
        } catch (ConnectException ex) {
            throw new HttpHostConnectException(host, ex);
        }
        conn.bind(sock);
    }