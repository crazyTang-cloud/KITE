    synchronized HttpClientConnection getConnection(final HttpRoute route, final Object state) {
        if (this.shutdown) {
            throw new IllegalStateException("Connection manager has been shut down");
        }
        if (this.log.isDebugEnabled()) {
            this.log.debug("Get connection for route " + route);
        }
        if (this.leased) {
            throw new IllegalStateException("Connection is still allocated");
        }
        if (!LangUtils.equals(this.route, route) || !LangUtils.equals(this.state, state)) {
            closeConnection();
        }
        this.route = route;
        this.state = state;
        checkExpiry();
        if (this.conn == null) {
            this.conn = this.connFactory.create(this.connConfig);
        }
        this.leased = true;
        return this.conn;
    }