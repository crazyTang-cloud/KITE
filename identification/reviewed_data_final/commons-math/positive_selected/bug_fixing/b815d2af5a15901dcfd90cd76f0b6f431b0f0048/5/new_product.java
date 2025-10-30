    public double getOffset(final Point<Euclidean2D> point) {
        Coordinates2D p2 = (Coordinates2D) point;
        return MathArrays.linearCombination(sin, p2.getX(), -cos, p2.getY(), 1.0, originOffset);
    }