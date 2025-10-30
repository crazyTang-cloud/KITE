        void combineShouldReturnMetadataWhenOnlyMetadata() {
            assertThat(MessageProperties.ReadProfile.combine(
                    MessageProperties.ReadProfile.Metadata,
                    MessageProperties.ReadProfile.Metadata))
                .isEqualTo(MessageProperties.ReadProfile.Metadata);
        }