    public void pathMatcherTest() {
        PathMatcher pathMatcher = new PathMatcher();
        String path = "/testService/test";
        pathMatcher.setPath(path);
        assertTrue(pathMatcher.isMatch(path));
        assertTrue(pathMatcher.isMatch(path.toUpperCase()));
        pathMatcher.setCaseSensitive(true);
        assertFalse(pathMatcher.isMatch(path.toUpperCase()));

    }