package com.project.model.entity.enums;

public enum StatusMentor {
    PENDING("Chờ duyệt", "warning"),
    CONFIRM("Đang tư vấn", "info"),
    COMPLETED("Hoàn thành", "success"),
    CANCELLED("Đã hủy", "danger");

    private final String displayName;
    private final String colorClass;

    StatusMentor(String displayName, String colorClass) {
        this.displayName = displayName;
        this.colorClass = colorClass;
    }

    public String getDisplayName() { return displayName; }
    public String getColorClass() { return "bg-" + colorClass; }
}
