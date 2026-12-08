package com.shiftsync.dto;

import java.util.List;

public class HandoverAnalysisResponse {

    private String summary;
    private String operationalImpact;
    private String suggestedPriority;
    private String priorityReason;
    private List<String> missingInformation;
    private List<String> incomingShiftActions;

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getOperationalImpact() {
        return operationalImpact;
    }

    public void setOperationalImpact(String operationalImpact) {
        this.operationalImpact = operationalImpact;
    }

    public String getSuggestedPriority() {
        return suggestedPriority;
    }

    public void setSuggestedPriority(String suggestedPriority) {
        this.suggestedPriority = suggestedPriority;
    }

    public String getPriorityReason() {
        return priorityReason;
    }

    public void setPriorityReason(String priorityReason) {
        this.priorityReason = priorityReason;
    }

    public List<String> getMissingInformation() {
        return missingInformation;
    }

    public void setMissingInformation(List<String> missingInformation) {
        this.missingInformation = missingInformation;
    }

    public List<String> getIncomingShiftActions() {
        return incomingShiftActions;
    }

    public void setIncomingShiftActions(List<String> incomingShiftActions) {
        this.incomingShiftActions = incomingShiftActions;
    }
}