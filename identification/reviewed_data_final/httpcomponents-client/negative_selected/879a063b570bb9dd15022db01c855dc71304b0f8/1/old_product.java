    public void process(final HttpRequest request, final EntityDetails entity, final HttpContext context)
            throws HttpException, IOException {
        Args.notNull(request, "HTTP request");

        final String method = request.getMethod();
        if (method.equalsIgnoreCase("CONNECT")) {
            return;
        }

        if (this.defaultHeaders != null) {
            for (final Header defHeader : this.defaultHeaders) {
                if(!request.containsHeader(defHeader.getName())) {
                    request.addHeader(defHeader);
                }
            }
        }
    }