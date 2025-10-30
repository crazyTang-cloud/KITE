    void getFetchTypeShouldReturnMetadataWhenMinimal() {
        assertThat(FetchGroupConverter.getFetchType(FetchGroup.MINIMAL))
            .isEqualTo(MessageMapper.FetchType.Metadata);
    }