			public void run() {
				Thread thread = Thread.currentThread();
				ClassLoader originalClassLoader = thread.getContextClassLoader();
				thread.setContextClassLoader(userClassLoader);
				try {
					command.run();
				}
				finally {
					thread.setContextClassLoader(originalClassLoader);
				}
			}