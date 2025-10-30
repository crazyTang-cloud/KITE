  public Operation getOperation() {
    if (ALL.equals(operation))
      return Operation.ALL;
    return Operation.valueOf(operation);
  }