    public void applyStateShouldSetFlaggedOnlyWhenUnsetPatchAppliedToFlaggedState() {
        UpdateMessagePatch testee = UpdateMessagePatch.builder().build();
        boolean isFlaggedSet = true;
        List<Flags.Flag> updatedFlags = Arrays.asList(testee.applyToState(false, false, isFlaggedSet).getSystemFlags());
        assertThat(updatedFlags).containsExactly(Flags.Flag.FLAGGED);
    }