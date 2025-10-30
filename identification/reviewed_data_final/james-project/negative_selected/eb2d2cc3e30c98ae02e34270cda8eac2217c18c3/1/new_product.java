    public void event(Event event) {
        if (event instanceof MailboxDeletion) {
            try {
                MailboxSession mailboxSession = sessionProvider.createSystemSession(event.getUser().asString());
                AnnotationMapper annotationMapper = mailboxSessionMapperFactory.getAnnotationMapper(mailboxSession);
                MailboxId mailboxId = ((MailboxDeletion) event).getMailboxId();

                deleteRelatedAnnotations(mailboxId, annotationMapper);
            } catch (MailboxException e) {
                logger.error("Unable to look up AnnotationMapper", e);
            }
        }
    }