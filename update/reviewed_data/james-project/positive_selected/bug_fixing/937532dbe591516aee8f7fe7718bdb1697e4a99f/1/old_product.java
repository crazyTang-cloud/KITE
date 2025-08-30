    public static String listToString(List<String> strings) {
        return arrayToString(Iterables.toArray(strings, String.class));
    }