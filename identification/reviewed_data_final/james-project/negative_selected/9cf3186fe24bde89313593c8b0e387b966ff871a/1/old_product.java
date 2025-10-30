        public MessageMoveEvent build() {
            Preconditions.checkNotNull(user, "'user' is mandatory");
            Preconditions.checkNotNull(messageMoves, "'messageMoves' is mandatory");

            ImmutableMap<MessageUid, MailboxMessage> messages = messagesBuilder.build();

            return new MessageMoveEvent(user, messageMoves, messages);
        }