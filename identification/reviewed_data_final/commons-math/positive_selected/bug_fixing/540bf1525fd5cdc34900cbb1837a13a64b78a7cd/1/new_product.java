    public boolean contains(final Vector2D p) {
        return FastMath.abs(getOffset(p)) < 1.0e-10;
    }