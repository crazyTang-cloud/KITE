    public void testAuthChallengeWithValue() {
        final AuthChallenge authChallenge = new AuthChallenge(ChallengeType.TARGET, "Basic", "blah", null);
        Assert.assertEquals("Basic", authChallenge.getScheme());
        Assert.assertEquals("blah", authChallenge.getValue());
        Assert.assertEquals(null, authChallenge.getParams());
        Assert.assertEquals("Basic blah", authChallenge.toString());
    }