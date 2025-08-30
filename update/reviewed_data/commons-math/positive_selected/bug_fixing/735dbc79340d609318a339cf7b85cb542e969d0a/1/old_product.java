    public String toString(final NumberFormat format) {
        return new Vector3DFormat(format).format(toVector3D());
    }