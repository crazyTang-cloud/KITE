  public boolean acceptsFile(Path file) {
    if (startDate == null && endDate == null) {
      return true;
    }

    if (endDate == null) {
      return getEndTimeOf(file).isAfter(startDate);
    }

    if (startDate == null) {
      return getStartTimeOf(file).isBefore(endDate);
    }

    return (getEndTimeOf(file).isAfter(startDate) && getStartTimeOf(file).isBefore(endDate));

  }