    public static <S> List<Double> comparatorPermutation(final List<S> data,
                                                         final Comparator<S> comparator) {
        List<S> sortedData = new ArrayList<S> (data);
        Collections.sort(sortedData, comparator);

        return inducedPermutation(data, sortedData);
    }