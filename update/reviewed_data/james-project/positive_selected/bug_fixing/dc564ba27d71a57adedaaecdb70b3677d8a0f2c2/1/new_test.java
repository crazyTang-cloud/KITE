    public void applyStateShouldSetFlaggedOnlyWhenUnsetPatchAppliedToFlaggedState() {
        UpdateMessagePatch testee = UpdateMessagePatch.builder().build();
        Flags isFlaggedSet = new Flags(Flags.Flag.FLAGGED);
        List<Flags.Flag> updatedFlags = Arrays.asList(testee.applyToState(isFlaggedSet).getSystemFlags());
        assertThat(updatedFlags).containsExactly(Flags.Flag.FLAGGED);
    }