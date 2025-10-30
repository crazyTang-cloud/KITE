    public void init(MailetConfig mailetConfig) throws MessagingException {
        super.init(mailetConfig);
        attachStackTrace = getInitParameter("attachStackTrace", false);
        to = Optional.fromNullable(getInitParameter("to"));
    }