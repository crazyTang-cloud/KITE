    public boolean isMdnSentAutomatically(Mail mail) throws MessagingException {
        ResultCollector resultCollector = new ResultCollector(false);
        MimeStreamParser parser = new MimeStreamParser(MimeConfig.custom()
            .setMaxContentLen(1024 * 1024) // there's no reason for a mdn report to be bigger than 1MiB
            .setMaxHeaderCount(-1)
            .setMaxHeaderLen(-1)
            .setMaxLineLen(-1)
            .setHeadlessParsing(mail.getMessage().getContentType())
            .build());
        parser.setContentHandler(createMdnContentHandler(resultCollector));
        try {
            parser.parse(mail.getMessage().getInputStream());
        } catch (MimeException e) {
            throw new MessagingException("Can not parse Mime", e);
        } catch (IOException e) {
            // there's no reason for a mdn report to be bigger than 1MiB
            if (e.getMessage().startsWith("Input stream limit exceeded")) {
                return false;
            }
            throw new MessagingException("Can not read content", e);
        }
        return resultCollector.getResult();
    }