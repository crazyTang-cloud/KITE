    public long[] getExpendedDelays() {
        long[] delaysAsLong = new long[calcTotalAttempts(delays)];
        Iterator<Delay> i = delays.iterator();
        int idx = 0;
        while (i.hasNext()) {
            Delay delay = i.next();
            for (int j = 0; j < delay.getAttempts(); j++) {
                delaysAsLong[idx++] = delay.getDelayTime();
            }
        }
        return delaysAsLong;
    }