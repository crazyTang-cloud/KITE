    public void downloadMayFailWhenUnableToCreateAttachmentMapper() throws Exception {
        MailboxSession mailboxSession = mock(MailboxSession.class);
        MailboxSessionMapperFactory mailboxSessionMapperFactory = mock(MailboxSessionMapperFactory.class);
        when(mailboxSessionMapperFactory.createAttachmentMapper(mailboxSession))
            .thenThrow(new MailboxException());
        SimpleTokenFactory nullSimpleTokenFactory = null;

        DownloadServlet testee = new DownloadServlet(mailboxSessionMapperFactory, nullSimpleTokenFactory);

        HttpServletResponse resp = mock(HttpServletResponse.class);
        testee.download(mailboxSession, DownloadPath.from("/blobId"), resp);

        verify(resp).setStatus(500);
    }