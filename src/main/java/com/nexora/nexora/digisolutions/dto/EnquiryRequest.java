package com.nexora.nexora.digisolutions.dto;

import jakarta.validation.constraints.*;

public class EnquiryRequest {
    @NotBlank @Size(max = 120)
    private String fullName;
    @NotBlank @Pattern(regexp = "^[+]?[0-9 ()-]{7,20}$")
    private String phoneNumber;
    @Email @NotBlank @Size(max = 180)
    private String emailAddress;
    @NotBlank @Size(max = 120)
    private String serviceRequired;
    @NotBlank @Size(max = 4000)
    private String message;

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getEmailAddress() { return emailAddress; }
    public void setEmailAddress(String emailAddress) { this.emailAddress = emailAddress; }
    public String getServiceRequired() { return serviceRequired; }
    public void setServiceRequired(String serviceRequired) { this.serviceRequired = serviceRequired; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
