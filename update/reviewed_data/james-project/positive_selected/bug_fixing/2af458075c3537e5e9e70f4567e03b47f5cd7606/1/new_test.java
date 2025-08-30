    void addPartContentShouldModifyPartContentWhenAlreadySpecified() {
        int[] path = {12};
        assertThat(
            FetchGroup.MINIMAL
                .addPartContent(new MimePath(path), EnumSet.noneOf(Profile.class))
                .addPartContent(new MimePath(path), EnumSet.of(Profile.HEADERS)))
            .isEqualTo(new FetchGroup(EnumSet.noneOf(Profile.class),
                ImmutableSet.of(new PartContentDescriptor(EnumSet.of(Profile.HEADERS), new MimePath(path)))));
    }