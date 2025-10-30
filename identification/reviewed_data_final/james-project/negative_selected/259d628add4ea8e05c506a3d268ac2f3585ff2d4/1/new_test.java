        void emptyStringListShouldBeSerializedAndBack() {
            AttributeValue<?> expected = AttributeValue.ofAny(ImmutableList.<String>of());

            JsonNode json = expected.toJson();
            AttributeValue<?> actual = AttributeValue.fromJson(json);

            assertThat(actual).isEqualTo(expected);
        }