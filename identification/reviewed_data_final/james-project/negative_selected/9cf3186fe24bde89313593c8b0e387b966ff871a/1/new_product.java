        public MessageMoveEvent build() {
            Preconditions.checkNotNull(user, "'user' is mandatory");
            Preconditions.checkNotNull(messageMoves, "'messageMoves' is mandatory");

            return new MessageMoveEvent(user, messageMoves, messageIds.build());
        }