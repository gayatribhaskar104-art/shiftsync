
package com.shiftsync.dto;

import jakarta.validation.constraints.NotBlank;

public class CreateHandoverRequest {

    @NotBlank
    private String outgoingShift;

    @NotBlank
    private String incomingShift;

    @NotBlank
    private String department;

    @NotBlank
    private String equipment;

    @NotBlank
    private String notes;

    public String getOutgoingShift() { return outgoingShift; }
    public void setOutgoingShift(String outgoingShift) {
        this.outgoingShift = outgoingShift;
    }

    public String getIncomingShift() { return incomingShift; }
    public void setIncomingShift(String incomingShift) {
        this.incomingShift = incomingShift;
    }

    public String getDepartment() { return department; }
    public void setDepartment(String department) {
        this.department = department;
    }

    public String getEquipment() { return equipment; }
    public void setEquipment(String equipment) {
        this.equipment = equipment;
    }

    public String getNotes() { return notes; }
    public void setNotes(String notes) {
        this.notes = notes;
    }
}
