package com.vehiclerental.dto;

import com.vehiclerental.entity.enums.VehicleStatus;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class VehicleDtos {

    public static class CategoryRequest {
        @NotBlank(message = "Category name is required")
        @Size(max = 80)
        private String name;
        @Size(max = 255)
        private String description;
        private Boolean active = true;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public Boolean getActive() { return active; }
        public void setActive(Boolean active) { this.active = active; }
    }

    public static class BrandRequest {
        @NotBlank(message = "Brand name is required")
        @Size(max = 80)
        private String name;
        @Size(max = 80)
        private String country;
        @Size(max = 255)
        private String description;
        private Boolean active = true;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getCountry() { return country; }
        public void setCountry(String country) { this.country = country; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public Boolean getActive() { return active; }
        public void setActive(Boolean active) { this.active = active; }
    }

    public static class VehicleRequest {
        @NotBlank(message = "Vehicle name is required")
        @Size(max = 120)
        private String name;
        @NotNull(message = "Brand is required")
        private Long brandId;
        @NotNull(message = "Category is required")
        private Long categoryId;
        private String subType;
        @NotBlank(message = "Model is required")
        @Size(max = 80)
        private String model;
        @NotBlank(message = "Registration number is required")
        @Size(max = 40)
        private String registrationNumber;
        @NotBlank(message = "Fuel type is required")
        private String fuelType;
        @NotBlank(message = "Transmission is required")
        private String transmission;
        @NotNull(message = "Seating capacity is required")
        @Min(1) @Max(60)
        private Integer seatingCapacity;
        @NotNull(message = "Manufacturing year is required")
        @Min(1980) @Max(2035)
        private Integer manufacturingYear;
        @NotNull(message = "Daily price is required")
        @DecimalMin("0.01")
        private BigDecimal dailyPrice;
        @NotNull(message = "Hourly price is required")
        @DecimalMin("0.01")
        private BigDecimal hourlyPrice;
        private String imageUrl;
        private String description;
        private String color;
        private String mileage;
        private String currentFuelLevel;
        private Integer currentBatteryPercent;
        private VehicleStatus status = VehicleStatus.AVAILABLE;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public Long getBrandId() { return brandId; }
        public void setBrandId(Long brandId) { this.brandId = brandId; }
        public Long getCategoryId() { return categoryId; }
        public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
        public String getSubType() { return subType; }
        public void setSubType(String subType) { this.subType = subType; }
        public String getModel() { return model; }
        public void setModel(String model) { this.model = model; }
        public String getRegistrationNumber() { return registrationNumber; }
        public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }
        public String getFuelType() { return fuelType; }
        public void setFuelType(String fuelType) { this.fuelType = fuelType; }
        public String getTransmission() { return transmission; }
        public void setTransmission(String transmission) { this.transmission = transmission; }
        public Integer getSeatingCapacity() { return seatingCapacity; }
        public void setSeatingCapacity(Integer seatingCapacity) { this.seatingCapacity = seatingCapacity; }
        public Integer getManufacturingYear() { return manufacturingYear; }
        public void setManufacturingYear(Integer manufacturingYear) { this.manufacturingYear = manufacturingYear; }
        public BigDecimal getDailyPrice() { return dailyPrice; }
        public void setDailyPrice(BigDecimal dailyPrice) { this.dailyPrice = dailyPrice; }
        public BigDecimal getHourlyPrice() { return hourlyPrice; }
        public void setHourlyPrice(BigDecimal hourlyPrice) { this.hourlyPrice = hourlyPrice; }
        public String getImageUrl() { return imageUrl; }
        public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getColor() { return color; }
        public void setColor(String color) { this.color = color; }
        public String getMileage() { return mileage; }
        public void setMileage(String mileage) { this.mileage = mileage; }
        public String getCurrentFuelLevel() { return currentFuelLevel; }
        public void setCurrentFuelLevel(String currentFuelLevel) { this.currentFuelLevel = currentFuelLevel; }
        public Integer getCurrentBatteryPercent() { return currentBatteryPercent; }
        public void setCurrentBatteryPercent(Integer currentBatteryPercent) { this.currentBatteryPercent = currentBatteryPercent; }
        public VehicleStatus getStatus() { return status; }
        public void setStatus(VehicleStatus status) { this.status = status; }
    }

    public static class VehicleResponse {
        private Long id;
        private String name;
        private Long brandId;
        private String brandName;
        private Long categoryId;
        private String categoryName;
        private String subType;
        private String model;
        private String registrationNumber;
        private String fuelType;
        private String transmission;
        private Integer seatingCapacity;
        private Integer manufacturingYear;
        private BigDecimal dailyPrice;
        private BigDecimal hourlyPrice;
        private String imageUrl;
        private String description;
        private String color;
        private String mileage;
        private String currentFuelLevel;
        private Integer currentBatteryPercent;
        private VehicleStatus status;
        private LocalDateTime createdAt;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public Long getBrandId() { return brandId; }
        public void setBrandId(Long brandId) { this.brandId = brandId; }
        public String getBrandName() { return brandName; }
        public void setBrandName(String brandName) { this.brandName = brandName; }
        public Long getCategoryId() { return categoryId; }
        public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
        public String getCategoryName() { return categoryName; }
        public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
        public String getSubType() { return subType; }
        public void setSubType(String subType) { this.subType = subType; }
        public String getModel() { return model; }
        public void setModel(String model) { this.model = model; }
        public String getRegistrationNumber() { return registrationNumber; }
        public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }
        public String getFuelType() { return fuelType; }
        public void setFuelType(String fuelType) { this.fuelType = fuelType; }
        public String getTransmission() { return transmission; }
        public void setTransmission(String transmission) { this.transmission = transmission; }
        public Integer getSeatingCapacity() { return seatingCapacity; }
        public void setSeatingCapacity(Integer seatingCapacity) { this.seatingCapacity = seatingCapacity; }
        public Integer getManufacturingYear() { return manufacturingYear; }
        public void setManufacturingYear(Integer manufacturingYear) { this.manufacturingYear = manufacturingYear; }
        public BigDecimal getDailyPrice() { return dailyPrice; }
        public void setDailyPrice(BigDecimal dailyPrice) { this.dailyPrice = dailyPrice; }
        public BigDecimal getHourlyPrice() { return hourlyPrice; }
        public void setHourlyPrice(BigDecimal hourlyPrice) { this.hourlyPrice = hourlyPrice; }
        public String getImageUrl() { return imageUrl; }
        public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getColor() { return color; }
        public void setColor(String color) { this.color = color; }
        public String getMileage() { return mileage; }
        public void setMileage(String mileage) { this.mileage = mileage; }
        public String getCurrentFuelLevel() { return currentFuelLevel; }
        public void setCurrentFuelLevel(String currentFuelLevel) { this.currentFuelLevel = currentFuelLevel; }
        public Integer getCurrentBatteryPercent() { return currentBatteryPercent; }
        public void setCurrentBatteryPercent(Integer currentBatteryPercent) { this.currentBatteryPercent = currentBatteryPercent; }
        public VehicleStatus getStatus() { return status; }
        public void setStatus(VehicleStatus status) { this.status = status; }
        public LocalDateTime getCreatedAt() { return createdAt; }
        public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    }
}
