    public FetchGroup addPartContent(MimePath path, int content) {
        PartContentDescriptor newContent = retrieveUpdatedPartContentDescriptor(path, content);

        return new FetchGroup(this.content,
            Stream.concat(
                partContentDescriptors.stream()
                    .filter(descriptor -> !descriptor.path().equals(path)),
                Stream.of(newContent))
                .collect(Guavate.toImmutableSet()));
    }