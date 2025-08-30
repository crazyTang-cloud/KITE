    public void setValidFor(final long duration, final TimeUnit tunit) {
        this.validDuration = (tunit != null ? tunit : TimeUnit.MILLISECONDS).toMillis(duration);
    }