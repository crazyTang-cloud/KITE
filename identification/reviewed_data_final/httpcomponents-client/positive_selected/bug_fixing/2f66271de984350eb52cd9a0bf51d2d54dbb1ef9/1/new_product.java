    public boolean handleAuthChallenge(
            final HttpHost host,
            final ChallengeType challengeType,
            final HttpResponse response,
            final AuthenticationStrategy authStrategy,
            final AuthState authState,
            final HttpContext context) {

        if (this.log.isDebugEnabled()) {
            this.log.debug(host.toHostString() + " requested authentication");
        }
        try {
            final Header[] headers = response.getHeaders(
                    challengeType == ChallengeType.PROXY ? HttpHeaders.PROXY_AUTHENTICATE : HttpHeaders.WWW_AUTHENTICATE);
            final Map<String, AuthChallenge> challengeMap = new HashMap<>();
            for (Header header: headers) {
                final CharArrayBuffer buffer;
                final int pos;
                if (header instanceof FormattedHeader) {
                    buffer = ((FormattedHeader) header).getBuffer();
                    pos = ((FormattedHeader) header).getValuePos();
                } else {
                    final String s = header.getValue();
                    if (s == null) {
                        continue;
                    }
                    buffer = new CharArrayBuffer(s.length());
                    buffer.append(s);
                    pos = 0;
                }
                final ParserCursor cursor = new ParserCursor(pos, buffer.length());
                final List<AuthChallenge> authChallenges;
                try {
                    authChallenges = parser.parse(buffer, cursor);
                } catch (ParseException ex) {
                    if (this.log.isWarnEnabled()) {
                        this.log.warn("Malformed challenge: " + header.getValue());
                    }
                    continue;
                }
                for (AuthChallenge authChallenge: authChallenges) {
                    final String scheme = authChallenge.getScheme().toLowerCase(Locale.ROOT);
                    if (!challengeMap.containsKey(scheme)) {
                        challengeMap.put(scheme, authChallenge);
                    }
                }
            }
            if (challengeMap.isEmpty()) {
                this.log.debug("Response contains no valid authentication challenges");
                clearCache(host, context);
                authState.reset();
                return false;
            }

            final AuthScheme authScheme = authState.getAuthScheme();
            switch (authState.getState()) {
            case FAILURE:
                return false;
            case SUCCESS:
                authState.reset();
                break;
            case CHALLENGED:
            case HANDSHAKE:
                if (authScheme == null) {
                    this.log.debug("Auth scheme is null");
                    clearCache(host, context);
                    authState.reset();
                    authState.setState(AuthProtocolState.FAILURE);
                    return false;
                }
            case UNCHALLENGED:
                if (authScheme != null) {
                    final String id = authScheme.getSchemeName();
                    final AuthChallenge challenge = challengeMap.get(id.toLowerCase(Locale.ROOT));
                    if (challenge != null) {
                        this.log.debug("Authorization challenge processed");
                        authScheme.processChallenge(challengeType, challenge);
                        if (authScheme.isComplete()) {
                            this.log.debug("Authentication failed");
                            clearCache(host, context);
                            authState.reset();
                            authState.setState(AuthProtocolState.FAILURE);
                            return false;
                        } else {
                            authState.setState(AuthProtocolState.HANDSHAKE);
                            return true;
                        }
                    } else {
                        authState.reset();
                        // Retry authentication with a different scheme
                    }
                }
            }
            final Queue<AuthOption> authOptions = authStrategy.select(challengeType, host, challengeMap, context);
            if (authOptions != null && !authOptions.isEmpty()) {
                if (this.log.isDebugEnabled()) {
                    this.log.debug("Selected authentication options: " + authOptions);
                }
                authState.setState(AuthProtocolState.CHALLENGED);
                authState.update(authOptions);
                return true;
            } else {
                return false;
            }
        } catch (final MalformedChallengeException ex) {
            if (this.log.isWarnEnabled()) {
                this.log.warn("Malformed challenge: " +  ex.getMessage());
            }
            authState.reset();
            return false;
        }
    }