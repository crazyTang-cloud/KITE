    public Coordinates3D intersection(final Line line) {
        final Coordinates3D closest = closestPoint(line);
        return line.contains(closest) ? closest : null;
    }