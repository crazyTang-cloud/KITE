  public void toStringContainsAllVariables() {
    assertThat(value.toString()).contains(Boolean.toString(true)).contains(COLUMN_NAME)
        .contains(VALUE.toString()).contains(DATA_TYPE.toString());
  }