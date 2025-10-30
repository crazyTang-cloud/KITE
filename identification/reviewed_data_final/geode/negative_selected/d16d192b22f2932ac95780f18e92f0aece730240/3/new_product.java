  protected String getClasspath(final String userClasspath) {
    String classpath = getSystemClasspath();

    if (StringUtils.isNotBlank(userClasspath)) {
      classpath += (File.pathSeparator + userClasspath);
    }

    return classpath;
  }