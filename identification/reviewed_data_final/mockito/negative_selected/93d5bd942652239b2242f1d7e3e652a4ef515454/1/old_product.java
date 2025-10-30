    StubbingArgMismatches getStubbingArgMismatches(Iterable<Object> mocks) {
        StubbingArgMismatches mismatches = new StubbingArgMismatches();
        for (Invocation i : AllInvocationsFinder.find(mocks)) {
            if (i.stubInfo() != null) {
                continue;
            }
            for (Stubbing stubbing : AllInvocationsFinder.findStubbings(mocks)) {
                //method name & mock matches
                if (!stubbing.wasUsed() && stubbing.getInvocation().getMock() == i.getMock()
                        && stubbing.getInvocation().getMethod().getName().equals(i.getMethod().getName())) {
                    mismatches.add(i, stubbing.getInvocation());
                }
            }
        }
        return mismatches;
    }