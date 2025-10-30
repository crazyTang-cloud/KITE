        public MessageMoveEvent build() {
            Preconditions.checkNotNull(session, "'session' is mandatory");
            Preconditions.checkNotNull(messageMoves, "'messageMoves' is mandatory");

            ImmutableMap<MessageUid, MailboxMessage> messages = messagesBuilder.build();
            Preconditions.checkArgument(!messages.isEmpty(), "'messages' should not be empty");

            return new MessageMoveEvent(session, messageMoves, messages);
        }