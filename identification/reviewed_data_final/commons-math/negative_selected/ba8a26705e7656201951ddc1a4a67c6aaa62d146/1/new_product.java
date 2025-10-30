    public static Object[] flatten(Object[] array) {
        final List<Object> list = new ArrayList<>();
        if (array != null) {
            for (Object o : array) {
                if (o instanceof Object[]) {
                    list.addAll(Arrays.asList(flatten((Object[]) o)));
                } else {
                    list.add(o);
                }
            }
        }
        return list.toArray();
    }