  public String getErrorMessage() {
    // if message is not null, use that
    if (getMessage() != null) {
      return getMessage();
    }

    // otherwise use exception's message
    if (throwable != null) {
      return throwable.getClass().getName() + ": " + throwable.getMessage();
    }

    return null;
  }