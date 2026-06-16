package diplom.vkr_guide.model;

public enum TopicStatus {
    PENDING_APPROVAL("На согласовании"),
    APPROVED("Утверждена"),
    REJECTED("Отклонена");

    private final String labelRu;

    TopicStatus(String labelRu) {
        this.labelRu = labelRu;
    }

    public String getLabelRu() {
        return labelRu;
    }
}
