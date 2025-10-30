        public void setMock(Object mock) {
            if (mock == null) {
                throw Reporter.methodDoesNotAcceptParameter("VerificationStartedEvent.setMock", "null parameter.");
            }
            MockitoMock mockitoMock = MockUtil.getMockitoMock(mock);
            if (!mockitoMock.isMock()) {
                throw Reporter.methodDoesNotAcceptParameter("VerificationStartedEvent.setMock", "parameter which is not a Mockito mock.\n" +
                    "  Received parameter: " + ValuePrinter.print(mock) + ".\n ");
            }
            MockCreationSettings originalMockSettings = this.originalMock.getHandler().getMockSettings();
            assertCompatibleTypes(mock, originalMockSettings);
            this.mock = mock;
        }