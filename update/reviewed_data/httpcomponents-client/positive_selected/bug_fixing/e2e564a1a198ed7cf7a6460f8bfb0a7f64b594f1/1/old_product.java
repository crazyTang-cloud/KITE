    public void connect(
            final SocketClientConnection conn,
            final HttpHost host,
            final InetAddress local,
            final HttpContext context,
            final HttpParams params) throws IOException {
        SchemeRegistry registry = getSchemeRegistry(context);
        Scheme schm = registry.getScheme(host.getSchemeName());
        SchemeSocketFactory sf = schm.getSchemeSocketFactory();

        InetAddress[] addresses = this.dnsResolver.resolve(host.getHostName());
        int port = schm.resolvePort(host.getPort());
        for (int i = 0; i < addresses.length; i++) {
            InetAddress address = addresses[i];
            boolean last = i == addresses.length - 1;

            Socket sock = sf.createSocket(params);
            conn.bind(sock);

            InetSocketAddress remoteAddress = new HttpInetSocketAddress(host, address, port);
            InetSocketAddress localAddress = null;
            if (local != null) {
                localAddress = new InetSocketAddress(local, 0);
            }
            if (this.log.isDebugEnabled()) {
                this.log.debug("Connecting to " + remoteAddress);
            }
            try {
                Socket connsock = sf.connectSocket(sock, remoteAddress, localAddress, params);
                conn.bind(connsock);
                return;
            } catch (ConnectException ex) {
                if (last) {
                    throw new HttpHostConnectException(host, ex);
                }
            } catch (ConnectTimeoutException ex) {
                if (last) {
                    throw ex;
                }
            }
            if (this.log.isDebugEnabled()) {
                this.log.debug("Connect to " + remoteAddress + " timed out. " +
                        "Connection will be retried using another IP address");
            }
        }
    }