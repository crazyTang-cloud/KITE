    public void incrementValue(T v, long increment) {
        Long count = freqTable.get(v);
        if (count == null) {
            freqTable.put(v, Long.valueOf(increment));
        } else {
            freqTable.put(v, Long.valueOf(count.longValue() + increment));
        }
    }