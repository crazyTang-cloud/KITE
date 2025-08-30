    public double getOffset(final Vector<Euclidean2D> point) {
        Vector2D p2 = (Vector2D) point;
        return sin * p2.getX() - cos * p2.getY() + originOffset;
    }