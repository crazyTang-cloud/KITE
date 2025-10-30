	public void getCuts_should_not_return_start_position_for_starting_anchor() {
		Cut[] cuts = AlignerHelper.getCuts(10, new Subproblem(5, 20, 10, 30), new int[] { 50, 50, 3 }, true);
		assertNotEquals(5, cuts[0].getQueryIndex());
	}