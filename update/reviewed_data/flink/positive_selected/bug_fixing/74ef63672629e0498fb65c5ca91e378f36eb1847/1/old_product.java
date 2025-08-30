	public static List<String> constructPythonCommands(Map<String, Path> filePathMap, Map<String, List<String>> parsedArgs) {
		List<String> commands = new ArrayList<>();
		if (parsedArgs.containsKey("py")) {
			String pythonFile = parsedArgs.get("py").get(0);
			Path pythonFilePath = new Path(pythonFile);
			filePathMap.put(pythonFilePath.getName(), pythonFilePath);
			commands.add(pythonFilePath.getName());
		}
		if (parsedArgs.containsKey("pym")) {
			String pyModule = parsedArgs.get("pym").get(0);
			commands.add("-m");
			commands.add(pyModule);
		}
		if (parsedArgs.containsKey("pyfs")) {
			List<String> pyFiles = parsedArgs.get("pyfs");
			for (String pyFile : pyFiles) {
				Path pyFilePath = new Path(pyFile);
				filePathMap.put(pyFilePath.getName(), pyFilePath);
			}
		}
		if (parsedArgs.containsKey("args")) {
			commands.addAll(parsedArgs.get("args"));
		}
		return commands;
	}