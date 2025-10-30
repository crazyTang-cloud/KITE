			public void run() {
				final Thread thread = Thread.currentThread();
				final ClassLoader originalClassLoader = thread.getContextClassLoader();
				thread.setContextClassLoader(userClassLoader);

				try {
					command.run();
				}
				finally {
					thread.setContextClassLoader(originalClassLoader);
				}
			}