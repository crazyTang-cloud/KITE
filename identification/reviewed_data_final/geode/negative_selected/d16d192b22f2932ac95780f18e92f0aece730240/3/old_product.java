  protected String getClasspath(final String userClasspath) {
    String classpath = getSystemClasspath();

    if (!StringUtils.isBlank(userClasspath)) {
      classpath += (File.pathSeparator + userClasspath);
    }

    return classpath;
  }