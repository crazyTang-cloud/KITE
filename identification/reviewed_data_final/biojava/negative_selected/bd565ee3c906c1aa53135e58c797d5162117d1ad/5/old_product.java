    public FastqBuilder withQuality(final String quality)
    {
        if (quality == null)
        {
            throw new IllegalArgumentException("quality must not be null");
        }
        if (this.quality == null)
        {
            this.quality = new StringBuilder(quality.length());
        }
        this.quality.replace(0, this.quality.length(), quality);
        return this;
    }