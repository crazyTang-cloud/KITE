	protected CompletableFuture<JarUploadResponseBody> handleRequest(
			@Nonnull final HandlerRequest<FileUpload, EmptyMessageParameters> request,
			@Nonnull final RestfulGateway gateway) throws RestHandlerException {

		final FileUpload fileUpload = request.getRequestBody();
		return CompletableFuture.supplyAsync(() -> {
			if (!fileUpload.getPath().getFileName().toString().endsWith(".jar")) {
				deleteUploadedFile(fileUpload);
				throw new CompletionException(new RestHandlerException(
					"Only Jar files are allowed.",
					HttpResponseStatus.BAD_REQUEST));
			} else {
				final Path destination = jarDir.resolve(fileUpload.getPath().getFileName());
				try {
					Files.move(fileUpload.getPath(), destination);
				} catch (IOException e) {
					deleteUploadedFile(fileUpload);
					throw new CompletionException(new RestHandlerException(
						String.format("Could not move uploaded jar file [%s] to [%s].",
							fileUpload.getPath(),
							destination),
						HttpResponseStatus.INTERNAL_SERVER_ERROR,
						e));
				}
				return new JarUploadResponseBody(fileUpload.getPath()
					.normalize()
					.toString());
			}
		}, executor);
	}