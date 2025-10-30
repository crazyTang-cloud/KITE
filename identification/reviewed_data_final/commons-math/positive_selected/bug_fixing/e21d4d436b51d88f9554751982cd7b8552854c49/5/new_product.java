    public Cartesian3D intersection(final Line line) {
        final Cartesian3D closest = closestPoint(line);
        return line.contains(closest) ? closest : null;
    }