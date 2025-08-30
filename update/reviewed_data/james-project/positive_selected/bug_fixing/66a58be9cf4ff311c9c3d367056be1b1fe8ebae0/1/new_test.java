    public void flagsEventsShouldBeReported() {
        MailboxListener.MailboxEvent event = eventFactory.flagsUpdated(session,
            Lists.newArrayList(UID),
            MAILBOX,
            Lists.newArrayList(UpdatedFlags.builder()
                .uid(UID)
                .modSeq(MOD_SEQ)
                .oldFlags(new Flags())
                .newFlags(NEW_FLAGS)
                .build()));
        mailboxRegistration.event(event);
        assertThat(mailboxRegistration.getImpactingEvents(UID)).containsExactly(new FlagsMessageEvent(INBOX, UID, NEW_FLAGS));
    }