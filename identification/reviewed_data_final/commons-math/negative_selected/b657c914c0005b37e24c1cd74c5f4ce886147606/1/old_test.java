    public void testSimplyConnected() {
        Cartesian2D[][] vertices = new Cartesian2D[][] {
            new Cartesian2D[] {
                new Cartesian2D(36.0, 22.0),
                new Cartesian2D(39.0, 32.0),
                new Cartesian2D(19.0, 32.0),
                new Cartesian2D( 6.0, 16.0),
                new Cartesian2D(31.0, 10.0),
                new Cartesian2D(42.0, 16.0),
                new Cartesian2D(34.0, 20.0),
                new Cartesian2D(29.0, 19.0),
                new Cartesian2D(23.0, 22.0),
                new Cartesian2D(33.0, 25.0)
            }
        };
        PolygonsSet set = buildSet(vertices);
        Assert.assertEquals(Region.Location.OUTSIDE, set.checkPoint(new Cartesian2D(50.0, 30.0)));
        checkPoints(Region.Location.INSIDE, set, new Cartesian2D[] {
            new Cartesian2D(30.0, 15.0),
            new Cartesian2D(15.0, 20.0),
            new Cartesian2D(24.0, 25.0),
            new Cartesian2D(35.0, 30.0),
            new Cartesian2D(19.0, 17.0)
        });
        checkPoints(Region.Location.OUTSIDE, set, new Cartesian2D[] {
            new Cartesian2D(50.0, 30.0),
            new Cartesian2D(30.0, 35.0),
            new Cartesian2D(10.0, 25.0),
            new Cartesian2D(10.0, 10.0),
            new Cartesian2D(40.0, 10.0),
            new Cartesian2D(50.0, 15.0),
            new Cartesian2D(30.0, 22.0)
        });
        checkPoints(Region.Location.BOUNDARY, set, new Cartesian2D[] {
            new Cartesian2D(30.0, 32.0),
            new Cartesian2D(34.0, 20.0)
        });
        checkVertices(set.getVertices(), vertices);
    }