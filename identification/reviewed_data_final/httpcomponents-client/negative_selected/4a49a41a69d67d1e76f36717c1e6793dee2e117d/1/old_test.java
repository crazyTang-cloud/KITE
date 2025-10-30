    public void testBuildEmptyEntity() throws Exception {
        final HttpEntity entity = EntityBuilder.create().build();
        Assert.assertNotNull(entity);
        entity.getContent();
    }