package model;

import java.io.Serializable;
import java.time.LocalDateTime;
public class Complaint implements Serializable {
    private static final long serialVersionUID = 1L;

    private int complaintId;
    private String complaintNumber;
    private int userId;
    private String category;
    private String title;
    private String description;
    private String priority;
    private String status;
    private int assignedToDepartment;
    private int assignedToStaff;
    private LocalDateTime submittedDate;
    private LocalDateTime lastUpdated;
    private LocalDateTime resolvedDate;
    private String attachmentPath;
    private boolean isFake;
    private String departmentName;
    private String staffName;
    private String userName;

    public Complaint() {
    }

    public Complaint(int userId, String category, String title, String description, String priority) {
        this.userId = userId;
        this.category = category;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.status = "SUBMITTED";
        this.isFake = false;
    }

    public int getComplaintId() {
        return complaintId;
    }

    public void setComplaintId(int complaintId) {
        this.complaintId = complaintId;
    }

    public String getComplaintNumber() {
        return complaintNumber;
    }

    public void setComplaintNumber(String complaintNumber) {
        this.complaintNumber = complaintNumber;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getAssignedToDepartment() {
        return assignedToDepartment;
    }

    public void setAssignedToDepartment(int assignedToDepartment) {
        this.assignedToDepartment = assignedToDepartment;
    }

    public int getAssignedToStaff() {
        return assignedToStaff;
    }

    public void setAssignedToStaff(int assignedToStaff) {
        this.assignedToStaff = assignedToStaff;
    }

    public LocalDateTime getSubmittedDate() {
        return submittedDate;
    }

    public void setSubmittedDate(LocalDateTime submittedDate) {
        this.submittedDate = submittedDate;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public LocalDateTime getResolvedDate() {
        return resolvedDate;
    }

    public void setResolvedDate(LocalDateTime resolvedDate) {
        this.resolvedDate = resolvedDate;
    }

    public String getAttachmentPath() {
        return attachmentPath;
    }

    public void setAttachmentPath(String attachmentPath) {
        this.attachmentPath = attachmentPath;
    }

    public boolean isFake() {
        return isFake;
    }

    public void setFake(boolean fake) {
        isFake = fake;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public String getStaffName() {
        return staffName;
    }

    public void setStaffName(String staffName) {
        this.staffName = staffName;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    @Override
    public String toString() {
        return "Complaint{" +
                "complaintId=" + complaintId +
                ", complaintNumber='" + complaintNumber + '\'' +
                ", userId=" + userId +
                ", category='" + category + '\'' +
                ", title='" + title + '\'' +
                ", priority='" + priority + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}
