  public void getErrorMessage() throws Exception {
    result = new CliFunctionResult("memberName", false, "message");
    assertThat(result.getErrorMessage()).isEqualTo("message");

    result = new CliFunctionResult("memberName", new Exception("exception message"), "message");
    assertThat(result.getErrorMessage()).isEqualTo("message");

    result = new CliFunctionResult("memberName", new Exception("exception message"), null);
    assertThat(result.getErrorMessage()).isEqualTo("java.lang.Exception: exception message");
  }