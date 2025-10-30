	public void testFindAll() {
		SimpleNode in = new SimpleNode("in");
		SimpleNode a = new SimpleNode("a", in);
		SimpleNode b = new SimpleNode("b", in);
		SimpleNode out = new SimpleNode("out", a, b);
		SimpleNode in2 = new SimpleNode("in2");
		in2.outgoings.add(b);

		Graph<SimpleNode> graph = new Graph<SimpleNode>(new SimpleNodeModifier(), in, in2);

		ArrayList<Graph<SimpleNode>.NodePath> retrievedNodes = new ArrayList<Graph<SimpleNode>.NodePath>();
		for (Graph<SimpleNode>.NodePath nodePath : graph.findAll(out, false))
			retrievedNodes.add(nodePath);

		List<Graph<SimpleNode>.NodePath> expected = new ArrayList<Graph<SimpleNode>.NodePath>();
		expected.add(graph.getPath(in, 0, 0));
		expected.add(graph.getPath(in, 1, 0));
		expected.add(graph.getPath(in2, 0, 0));

		Assert.assertEquals(expected, retrievedNodes);
	}