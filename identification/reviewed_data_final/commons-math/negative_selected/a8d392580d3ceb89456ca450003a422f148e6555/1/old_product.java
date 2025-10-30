    public long getCumFreq(T v) {
        if (getSumFreq() == 0) {
            return 0;
        }
        Comparator<? super T> c = freqTable.comparator();
        if (c == null) {
            c = new NaturalComparator<T>();
        }
        long result = 0;

        Long value = freqTable.get(v);
        if (value != null) {
            result = value.longValue();
        }

        if (c.compare(v, freqTable.firstKey()) < 0) {
            return 0;  // v is comparable, but less than first value
        }

        if (c.compare(v, freqTable.lastKey()) >= 0) {
            return getSumFreq();    // v is comparable, but greater than the last value
        }

        Iterator<T> values = valuesIterator();
        while (values.hasNext()) {
            T nextValue = values.next();
            if (c.compare(v, nextValue) > 0) {
                result += getCount(nextValue);
            } else {
                return result;
            }
        }
        return result;
    }