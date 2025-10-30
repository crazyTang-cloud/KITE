    public void testInfiniteLines_twoIntersecting() {
        // arrange
        Line line1 = new Line(new Cartesian2D(0, 0), new Cartesian2D(1, 1), 1e-10);
        Line line2 = new Line(new Cartesian2D(1, -1), new Cartesian2D(0, 0), 1e-10);

        List<SubHyperplane<Euclidean2D>> boundaries = new ArrayList<SubHyperplane<Euclidean2D>>();
        boundaries.add(line1.wholeHyperplane());
        boundaries.add(line2.wholeHyperplane());

        // act
        PolygonsSet poly = new PolygonsSet(boundaries, 1e-10);

        // assert
        Assert.assertEquals(1e-10, poly.getTolerance(), Precision.EPSILON);
        Assert.assertEquals(Double.POSITIVE_INFINITY, poly.getSize(), 1e-10);
        Assert.assertEquals(Double.POSITIVE_INFINITY, poly.getBoundarySize(), 1e-10);
        Assert.assertEquals(false, poly.isEmpty());
        Assert.assertEquals(false, poly.isFull());
        GeometryTestUtils.assertVectorEquals(Cartesian2D.NaN, (Cartesian2D) poly.getBarycenter(), 1e-10);

        Cartesian2D[][] vertices = poly.getVertices();
        Assert.assertEquals(1, vertices.length);

        Cartesian2D[] loop = vertices[0];
        Assert.assertEquals(3, loop.length);
        Assert.assertEquals(null, loop[0]);
        GeometryTestUtils.assertVectorEquals(line2.toSpace(new Cartesian1D(-Float.MAX_VALUE)), loop[1], 1e-10);
        GeometryTestUtils.assertVectorEquals(line2.toSpace(new Cartesian1D(Float.MAX_VALUE)), loop[2], 1e-10);

        checkPoints(Region.Location.INSIDE, poly, new Cartesian2D[] {
                new Cartesian2D(-1, 0),
                new Cartesian2D(-Float.MAX_VALUE, Float.MAX_VALUE / 2.0)
        });
        checkPoints(Region.Location.OUTSIDE, poly, new Cartesian2D[] {
                new Cartesian2D(1, 0),
                new Cartesian2D(Float.MAX_VALUE, Float.MAX_VALUE / 2.0)
         });
        checkPoints(Region.Location.BOUNDARY, poly, new Cartesian2D[] { Cartesian2D.ZERO });
    }