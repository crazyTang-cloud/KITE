  public void testEmptyConstructor() {
    ResourcePermission context = new ResourcePermission();
    assertEquals(Resource.NULL, context.getResource());
    assertEquals(Operation.NULL, context.getOperation());
    assertEquals(ResourcePermission.ALL, context.getTarget());
  }