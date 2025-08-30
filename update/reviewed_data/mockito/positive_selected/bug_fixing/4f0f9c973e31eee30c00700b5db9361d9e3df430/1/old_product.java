        public void setMock(Object mock) {
            if (mock == null) {
                throw Reporter.methodDoesNotAcceptParameter("VerificationStartedEvent.setMock", "null parameter.");
            }
            MockitoMock mockitoMock = MockUtil.getMockitoMock(mock);
            if (!mockitoMock.isMock()) {
                throw Reporter.methodDoesNotAcceptParameter("VerificationStartedEvent.setMock", "parameter which is not a Mockito mock.");
                //TODO! use ValuePrinter to print the object that was passed (also add coverage)
                //if the user passed wrong argument, lets show him what argument was passed to streamline debugging
            }
            MockCreationSettings originalMockSettings = this.originalMock.getHandler().getMockSettings();
            assertCompatibleTypes(mock, originalMockSettings);
            this.mock = mock;
        }