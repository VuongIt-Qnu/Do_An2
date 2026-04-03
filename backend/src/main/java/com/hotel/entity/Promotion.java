// package com.hotel.entity;

// import jakarta.persistence.*;
// import java.time.LocalDateTime;

// @Entity
// @Table(name = "promotions")
// public class Promotion {

//     @Id
//     @GeneratedValue(strategy = GenerationType.IDENTITY)
//     private Long id;

//     @Column(name = "code", unique = true, nullable = false)
//     private String code; // Mã khuyến mãi (VD: SUMMER2024, NEW10)

//     @Column(name = "description", columnDefinition = "TEXT")
//     private String description;

//     @Column(name = "discount_type", nullable = false)
//     private String discountType; // PERCENTAGE (%) hoặc FIXED_AMOUNT (đơn vị tiền)

//     @Column(name = "discount_value", nullable = false)
//     private Double discountValue; // Giá trị giảm (VD: 20 nếu 20% hoặc 100000 nếu 100k)

//     @Column(name = "max_discount", nullable = false)
//     private Double maxDiscount; // Giảm tối đa (nếu percentage)

//     @Column(name = "min_order_value", nullable = false)
//     private Double minOrderValue = 0.0; // Giá trị đơn hàng tối thiểu để áp dụng

//     @Column(name = "valid_from", nullable = false)
//     private LocalDateTime validFrom;

//     @Column(name = "valid_until", nullable = false)
//     private LocalDateTime validUntil;

//     @Column(name = "usage_limit")
//     private Integer usageLimit; // Giới hạn số lần sử dụng (null = không giới hạn)

//     @Column(name = "used_count", nullable = false)
//     private Integer usedCount = 0; // Số lần đã sử dụng

//     @Column(name = "is_active", nullable = false)
//     private Boolean isActive = true;

//     @Column(name = "created_at", nullable = false)
//     private LocalDateTime createdAt;

//     @Column(name = "updated_at")
//     private LocalDateTime updatedAt;

//     @PrePersist
//     protected void onCreate() {
//         createdAt = LocalDateTime.now();
//         updatedAt = LocalDateTime.now();
//     }

//     @PreUpdate
//     protected void onUpdate() {
//         updatedAt = LocalDateTime.now();
//     }

//     // Constructors
//     public Promotion() {}

//     public Promotion(String code, String description, String discountType, Double discountValue,
//                      Double maxDiscount, Double minOrderValue, LocalDateTime validFrom, 
//                      LocalDateTime validUntil, Integer usageLimit) {
//         this.code = code;
//         this.description = description;
//         this.discountType = discountType;
//         this.discountValue = discountValue;
//         this.maxDiscount = maxDiscount;
//         this.minOrderValue = minOrderValue;
//         this.validFrom = validFrom;
//         this.validUntil = validUntil;
//         this.usageLimit = usageLimit;
//     }

//     // Getters & Setters
//     public Long getId() { return id; }
//     public void setId(Long id) { this.id = id; }

//     public String getCode() { return code; }
//     public void setCode(String code) { this.code = code; }

//     public String getDescription() { return description; }
//     public void setDescription(String description) { this.description = description; }

//     public String getDiscountType() { return discountType; }
//     public void setDiscountType(String discountType) { this.discountType = discountType; }

//     public Double getDiscountValue() { return discountValue; }
//     public void setDiscountValue(Double discountValue) { this.discountValue = discountValue; }

//     public Double getMaxDiscount() { return maxDiscount; }
//     public void setMaxDiscount(Double maxDiscount) { this.maxDiscount = maxDiscount; }

//     public Double getMinOrderValue() { return minOrderValue; }
//     public void setMinOrderValue(Double minOrderValue) { this.minOrderValue = minOrderValue; }

//     public LocalDateTime getValidFrom() { return validFrom; }
//     public void setValidFrom(LocalDateTime validFrom) { this.validFrom = validFrom; }

//     public LocalDateTime getValidUntil() { return validUntil; }
//     public void setValidUntil(LocalDateTime validUntil) { this.validUntil = validUntil; }

//     public Integer getUsageLimit() { return usageLimit; }
//     public void setUsageLimit(Integer usageLimit) { this.usageLimit = usageLimit; }

//     public Integer getUsedCount() { return usedCount; }
//     public void setUsedCount(Integer usedCount) { this.usedCount = usedCount; }

//     public Boolean getIsActive() { return isActive; }
//     public void setIsActive(Boolean isActive) { this.isActive = isActive; }

//     public LocalDateTime getCreatedAt() { return createdAt; }
//     public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

//     public LocalDateTime getUpdatedAt() { return updatedAt; }
//     public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
// }
