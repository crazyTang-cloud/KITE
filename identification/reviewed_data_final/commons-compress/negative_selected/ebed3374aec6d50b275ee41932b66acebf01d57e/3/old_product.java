    public boolean equals(final Object o) {
        if (o instanceof X5455_ExtendedTimestamp) {
            final X5455_ExtendedTimestamp xf = (X5455_ExtendedTimestamp) o;

            // The ZipLong==ZipLong clauses handle the cases where both are null.
            // and only last 3 bits of flags matter.
            return (flags & 0x07) == (xf.flags & 0x07) &&
                    Objects.equals(modifyTime, xf.modifyTime) &&
                    Objects.equals(accessTime, xf.accessTime) &&
                    Objects.equals(createTime, xf.createTime);
        }
        return false;
    }