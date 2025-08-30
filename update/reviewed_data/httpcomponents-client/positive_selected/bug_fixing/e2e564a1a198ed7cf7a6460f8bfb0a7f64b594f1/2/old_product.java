    public void upgrade(
            final SocketClientConnection conn,
            final HttpHost host,
            final HttpContext context,
            final HttpParams params) throws IOException {
        SchemeRegistry registry = getSchemeRegistry(context);
        Scheme schm = registry.getScheme(host.getSchemeName());
        if (!(schm.getSchemeSocketFactory() instanceof SchemeLayeredSocketFactory)) {
            throw new IllegalArgumentException
                ("Target scheme (" + schm.getName() +
                 ") must have layered socket factory.");
        }
        SchemeLayeredSocketFactory lsf = (SchemeLayeredSocketFactory) schm.getSchemeSocketFactory();
        Socket sock;
        try {
            int port = schm.resolvePort(host.getPort());
            sock = lsf.createLayeredSocket(
                    conn.getSocket(), host.getHostName(), port, params);
        } catch (ConnectException ex) {
            throw new HttpHostConnectException(host, ex);
        }
        conn.bind(sock);
    }