    public Flags applyToState(boolean isSeen, boolean isAnswered, boolean isFlagged) {
        Flags newStateFlags = new Flags();

        boolean shouldMessageBeFlagged = isFlagged().isPresent() && isFlagged().get() || (!isFlagged().isPresent() && isFlagged);
        if (shouldMessageBeFlagged) {
            newStateFlags.add(Flags.Flag.FLAGGED);
        }
        boolean shouldMessageBeMarkAnswered = isAnswered().isPresent() && isAnswered().get() || (!isAnswered().isPresent() && isAnswered);
        if (shouldMessageBeMarkAnswered) {
            newStateFlags.add(Flags.Flag.ANSWERED);
        }
        boolean shouldMessageBeMarkSeen = isUnread().isPresent() && !isUnread().get() || (!isUnread().isPresent() && isSeen);
        if (shouldMessageBeMarkSeen) {
            newStateFlags.add(Flags.Flag.SEEN);
        }
        return newStateFlags;
    }