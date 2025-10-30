    static FetchGroup getFetchGroup(FetchData fetch) {
        FetchGroup result = FetchGroup.MINIMAL;

        if (fetch.isEnvelope()) {
            result = result.with(FetchGroup.Profile.HEADERS);
        }
        if (fetch.isBody() || fetch.isBodyStructure()) {
            result = result.with(FetchGroup.Profile.MIME_DESCRIPTOR);
        }

        Collection<BodyFetchElement> bodyElements = fetch.getBodyElements();
        if (bodyElements != null) {
            for (BodyFetchElement element : bodyElements) {
                final int sectionType = element.getSectionType();
                final int[] path = element.getPath();
                final boolean isBase = (path == null || path.length == 0);
                switch (sectionType) {
                    case BodyFetchElement.CONTENT:
                        if (isBase) {
                            result = addContent(result, path, isBase, FetchGroup.Profile.FULL_CONTENT);
                        } else {
                            result = addContent(result, path, isBase, FetchGroup.Profile.MIME_CONTENT);
                        }
                        break;
                    case BodyFetchElement.HEADER:
                    case BodyFetchElement.HEADER_NOT_FIELDS:
                    case BodyFetchElement.HEADER_FIELDS:
                        result = addContent(result, path, isBase, FetchGroup.Profile.HEADERS);
                        break;
                    case BodyFetchElement.MIME:
                        result = addContent(result, path, isBase, FetchGroup.Profile.MIME_HEADERS);
                        break;
                    case BodyFetchElement.TEXT:
                        result = addContent(result, path, isBase, FetchGroup.Profile.BODY_CONTENT);
                        break;
                    default:
                        break;
                }

            }
        }
        return result;
    }