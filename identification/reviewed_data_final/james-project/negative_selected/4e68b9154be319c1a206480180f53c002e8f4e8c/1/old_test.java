    void getFetchGroupShouldReturnCorrectValue(FetchData initial, FetchGroup expected) {
        assertThat(FetchDataConverter.getFetchGroup(initial))
            .isEqualTo(expected);
    }