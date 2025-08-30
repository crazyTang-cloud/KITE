    public Collection<MessageAttachment> getAttachments(List<CassandraMessageDAO.MessageAttachmentRepresentation> attachmentRepresentations) {
        Map<AttachmentId, Attachment> attachmentsById = attachmentsById(attachmentRepresentations.stream()
            .map(CassandraMessageDAO.MessageAttachmentRepresentation::getAttachmentId)
            .collect(Guavate.toImmutableSet()));

        return attachmentRepresentations.stream()
            .map(representation -> constructMessageAttachment(attachmentsById.get(representation.getAttachmentId()), representation))
            .collect(Guavate.toImmutableList());
    }