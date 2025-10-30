    protected long getResidentTimeSecs() {
        long diff = getCurrentDate().getTime() - responseDate.getTime();
        return (diff / 1000L);
    }