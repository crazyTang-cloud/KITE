	public void testConstructCommands() {
		List<Path> pyFilesList = new ArrayList<>();
		pyFilesList.add(new Path("a.py"));
		pyFilesList.add(new Path("b.py"));
		pyFilesList.add(new Path("c.py"));
		List<String> args = new ArrayList<>();
		args.add("--input");
		args.add("in.txt");

		PythonDriverOptions pythonDriverOptions = new PythonDriverOptions(
			"xxx", pyFilesList, args);
		List<String> commands = PythonDriver.constructPythonCommands(pythonDriverOptions);
		// verify the generated commands
		Assert.assertEquals(4, commands.size());
		Assert.assertEquals(commands.get(0), "-m");
		Assert.assertEquals(commands.get(1), "xxx");
		Assert.assertEquals(commands.get(2), "--input");
		Assert.assertEquals(commands.get(3), "in.txt");
	}