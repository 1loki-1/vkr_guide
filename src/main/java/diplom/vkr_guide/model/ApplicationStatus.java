package diplom.vkr_guide.model;

public enum ApplicationStatus {
    PENDING("На рассмотрении"),
    ACCEPTED("Принята"),
    REJECTED("Отклонена"),
    WITHDRAWN("Отозвана");

    public final String labelRu;

    ApplicationStatus(String labelRu) {
        this.labelRu = labelRu;
    }

    public String getLabelRu() {
        return labelRu;
    }
}