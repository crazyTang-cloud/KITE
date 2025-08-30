        void combineShouldReturnMetadataWhenOnlyMetadata() {
            assertThat(MessageProperties.ReadLevel.combine(
                    MessageProperties.ReadLevel.Metadata,
                    MessageProperties.ReadLevel.Metadata))
                .isEqualTo(MessageProperties.ReadLevel.Metadata);
        }