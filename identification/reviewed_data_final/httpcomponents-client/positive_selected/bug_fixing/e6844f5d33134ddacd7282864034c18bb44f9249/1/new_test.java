    public void testAuthChallengeWithValue() {
        final AuthChallenge authChallenge = new AuthChallenge(ChallengeType.TARGET, AuthSchemes.BASIC.id, "blah", null);
        Assert.assertEquals(AuthSchemes.BASIC.id, authChallenge.getScheme());
        Assert.assertEquals("blah", authChallenge.getValue());
        Assert.assertEquals(null, authChallenge.getParams());
        Assert.assertEquals(AuthSchemes.BASIC.id + " blah", authChallenge.toString());
    }