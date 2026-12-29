package com.vehiclerental.dto;

import com.vehiclerental.entity.enums.VerificationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class CustomerDtos {

    public static class UpdateProfileRequest {
        @NotBlank(message = "Full name is required")
        @Size(max = 120)
        private String fullName;
        @NotBlank(message = "Phone number is required")
        @Size(max = 25)
        private String phone;
        @Size(max = 300)
        private String address;
        private LocalDate dateOfBirth;
        @Size(max = 60)
        private String drivingLicenseNumber;
        private LocalDate licenseExpiryDate;
        @Size(max = 40)
        private String idProofType;
        @Size(max = 60)
        private String idProofNumber;

        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public String getAddress() { return address; }
        public void setAddress(String address) { this.address = address; }
        public LocalDate getDateOfBirth() { return dateOfBirth; }
        public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }
        public String getDrivingLicenseNumber() { return drivingLicenseNumber; }
        public void setDrivingLicenseNumber(String drivingLicenseNumber) { this.drivingLicenseNumber = drivingLicenseNumber; }
        public LocalDate getLicenseExpiryDate() { return licenseExpiryDate; }
        public void setLicenseExpiryDate(LocalDate licenseExpiryDate) { this.licenseExpiryDate = licenseExpiryDate; }
        public String getIdProofType() { return idProofType; }
        public void setIdProofType(String idProofType) { this.idProofType = idProofType; }
        public String getIdProofNumber() { return idProofNumber; }
        public void setIdProofNumber(String idProofNumber) { this.idProofNumber = idProofNumber; }
    }

    public static class AdminUpdateCustomerRequest extends UpdateProfileRequest {
        private Boolean active;
        private VerificationStatus verificationStatus;

        public Boolean getActive() { return active; }
        public void setActive(Boolean active) { this.active = active; }
        public VerificationStatus getVerificationStatus() { return verificationStatus; }
        public void setVerificationStatus(VerificationStatus verificationStatus) { this.verificationStatus = verificationStatus; }
    }

    public static class CustomerResponse {
        private Long id;
        private String fullName;
        private String email;
        private String phone;
        private String address;
        private LocalDate dateOfBirth;
        private String drivingLicenseNumber;
        private LocalDate licenseExpiryDate;
        private String idProofType;
        private String idProofNumber;
        private VerificationStatus verificationStatus;
        private boolean active;
        private LocalDateTime createdAt;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public String getAddress() { return address; }
        public void setAddress(String address) { this.address = address; }
        public LocalDate getDateOfBirth() { return dateOfBirth; }
        public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }
        public String getDrivingLicenseNumber() { return drivingLicenseNumber; }
        public void setDrivingLicenseNumber(String drivingLicenseNumber) { this.drivingLicenseNumber = drivingLicenseNumber; }
        public LocalDate getLicenseExpiryDate() { return licenseExpiryDate; }
        public void setLicenseExpiryDate(LocalDate licenseExpiryDate) { this.licenseExpiryDate = licenseExpiryDate; }
        public String getIdProofType() { return idProofType; }
        public void setIdProofType(String idProofType) { this.idProofType = idProofType; }
        public String getIdProofNumber() { return idProofNumber; }
        public void setIdProofNumber(String idProofNumber) { this.idProofNumber = idProofNumber; }
        public VerificationStatus getVerificationStatus() { return verificationStatus; }
        public void setVerificationStatus(VerificationStatus verificationStatus) { this.verificationStatus = verificationStatus; }
        public boolean isActive() { return active; }
        public void setActive(boolean active) { this.active = active; }
        public LocalDateTime getCreatedAt() { return createdAt; }
        public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    }
}
