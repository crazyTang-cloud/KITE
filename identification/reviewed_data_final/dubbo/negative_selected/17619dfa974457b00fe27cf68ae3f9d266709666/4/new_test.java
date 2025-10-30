    public void test_copyWithRemove() throws Exception {
        RouteRule r = RouteRule.parse("when1 = valueW1 & when3 != valueWx,valueWy & when2 = valueW4,valueW2,valueW3 & when2 != valueWu,valueWv",
                "then2 = valueT2,valueT4,valueT3 & then1 = valueT1");

        {
            RouteRule c = RouteRule.copyWithRemove(r, new HashSet<String>(Arrays.asList("when0", "when1")), null);
            assertEquals(RouteRule.parse("when3 != valueWx,valueWy & when2 = valueW4,valueW2,valueW3 & when2 != valueWu,valueWv",
                    "then2 = valueT2,valueT4,valueT3 & then1 = valueT1"), c);
        }
        {
            RouteRule c = RouteRule.copyWithRemove(r, null, new HashSet<String>(Arrays.asList("then1", "then0")));
            assertEquals(RouteRule.parse("when1 = valueW1 & when3 != valueWx,valueWy & when2 = valueW4,valueW2,valueW3 & when2 != valueWu,valueWv",
                    "then2 = valueT2,valueT4,valueT3"), c);
        }
        {
            RouteRule c = RouteRule.copyWithRemove(r, new HashSet<String>(Arrays.asList("when0", "when1")),
                    new HashSet<String>(Arrays.asList("then1", "then0")));
            assertEquals(RouteRule.parse("when3 != valueWx,valueWy & when2 = valueW4,valueW2,valueW3 & when2 != valueWu,valueWv",
                    "then2 = valueT2,valueT4,valueT3"), c);
        }
    }