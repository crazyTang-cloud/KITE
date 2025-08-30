    public static <E> TransformedList<E> transformedList(List<E> list,
                                                         Transformer<? super E, ? extends E> transformer) {
        TransformedList<E> decorated = new TransformedList<E>(list, transformer);
        if (transformer != null && list != null && list.size() > 0) {
            @SuppressWarnings("unchecked") // list is of type E
            E[] values = (E[]) list.toArray();
            list.clear();
            for(int i=0; i<values.length; i++) {
                decorated.decorated().add(transformer.transform(values[i]));
            }
        }
        return decorated;
    }