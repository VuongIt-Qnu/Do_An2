package com.hotel.service;

import com.hotel.dto.PromotionRequest;
import com.hotel.dto.PromotionResponse;
import com.hotel.entity.Promotion;
import com.hotel.repository.PromotionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PromotionService {

    private final PromotionRepository promotionRepository;

    public PromotionService(PromotionRepository promotionRepository) {
        this.promotionRepository = promotionRepository;
    }

    /**
     * Tạo promotion (Admin only)
     */
    @Transactional
    public PromotionResponse createPromotion(PromotionRequest request) {
        // Kiểm tra xem code đã tồn tại chưa
        if (promotionRepository.findByCode(request.getCode()).isPresent()) {
            throw new RuntimeException("Mã khuyến mãi đã tồn tại");
        }

        // Kiểm tra ngày hợp lệ
        if (request.getValidUntil().isBefore(request.getValidFrom())) {
            throw new RuntimeException("Thời gian kết thúc phải sau thời gian bắt đầu");
        }

        Promotion promotion = new Promotion();
        promotion.setCode(request.getCode().toUpperCase());
        promotion.setDescription(request.getDescription());
        promotion.setDiscountType(request.getDiscountType());
        promotion.setDiscountValue(request.getDiscountValue());
        promotion.setMaxDiscount(request.getMaxDiscount());
        promotion.setMinOrderValue(request.getMinOrderValue());
        promotion.setValidFrom(request.getValidFrom());
        promotion.setValidUntil(request.getValidUntil());
        promotion.setUsageLimit(request.getUsageLimit());

        Promotion savedPromotion = promotionRepository.save(promotion);
        return mapToResponse(savedPromotion);
    }

    /**
     * Cập nhật promotion (Admin only)
     */
    @Transactional
    public PromotionResponse updatePromotion(Long id, PromotionRequest request) {
        Promotion promotion = promotionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Khuyến mãi không tồn tại"));

        promotion.setDescription(request.getDescription());
        promotion.setDiscountType(request.getDiscountType());
        promotion.setDiscountValue(request.getDiscountValue());
        promotion.setMaxDiscount(request.getMaxDiscount());
        promotion.setMinOrderValue(request.getMinOrderValue());
        promotion.setValidFrom(request.getValidFrom());
        promotion.setValidUntil(request.getValidUntil());
        promotion.setUsageLimit(request.getUsageLimit());

        Promotion updatedPromotion = promotionRepository.save(promotion);
        return mapToResponse(updatedPromotion);
    }

    /**
     * Lấy tất cả promotion đang hoạt động
     */
    public List<PromotionResponse> getActivePromotions() {
        return promotionRepository.findActivePromotions(LocalDateTime.now())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Kiểm tra và áp dụng promotion code
     */
    public PromotionResponse validateAndApplyPromotion(String code, Double totalPrice) {
        Promotion promotion = promotionRepository.findValidPromotionByCode(code, LocalDateTime.now())
                .orElseThrow(() -> new RuntimeException("Mã khuyến mãi không hợp lệ hoặc đã hết hạn"));

        // Kiểm tra giới hạn sử dụng
        if (promotion.getUsageLimit() != null && promotion.getUsedCount() >= promotion.getUsageLimit()) {
            throw new RuntimeException("Mã khuyến mãi đã hết số lần sử dụng");
        }

        // Kiểm tra giá trị tối thiểu
        if (totalPrice < promotion.getMinOrderValue()) {
            throw new RuntimeException("Giá trị đơn hàng tối thiểu là " + promotion.getMinOrderValue());
        }

        return mapToResponse(promotion);
    }

    /**
     * Tính toán giảm giá
     */
    public Double calculateDiscount(String code, Double totalPrice) {
        Promotion promotion = promotionRepository.findValidPromotionByCode(code, LocalDateTime.now())
                .orElseThrow(() -> new RuntimeException("Mã khuyến mãi không hợp lệ"));

        double discount = 0;

        if ("PERCENTAGE".equals(promotion.getDiscountType())) {
            discount = (totalPrice * promotion.getDiscountValue()) / 100;
            // Giảm tối đa
            if (discount > promotion.getMaxDiscount()) {
                discount = promotion.getMaxDiscount();
            }
        } else if ("FIXED_AMOUNT".equals(promotion.getDiscountType())) {
            discount = promotion.getDiscountValue();
        }

        return Math.min(discount, totalPrice); // Không được giảm vượt quá tổng giá
    }

    /**
     * Áp dụng promotion (tăng lượt sử dụng)
     */
    @Transactional
    public void applyPromotion(String code) {
        Promotion promotion = promotionRepository.findByCode(code.toUpperCase())
                .orElseThrow(() -> new RuntimeException("Khuyến mãi không tồn tại"));

        promotion.setUsedCount(promotion.getUsedCount() + 1);

        // Vô hiệu hóa nếu đạt giới hạn sử dụng
        if (promotion.getUsageLimit() != null && promotion.getUsedCount() >= promotion.getUsageLimit()) {
            promotion.setIsActive(false);
        }

        promotionRepository.save(promotion);
    }

    /**
     * Xóa promotion (Admin only)
     */
    @Transactional
    public void deletePromotion(Long id) {
        Promotion promotion = promotionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Khuyến mãi không tồn tại"));

        promotionRepository.deleteById(id);
    }

    /**
     * Lấy tất cả promotion (Admin)
     */
    public List<PromotionResponse> getAllPromotions() {
        return promotionRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Map Promotion entity sang PromotionResponse DTO
     */
    private PromotionResponse mapToResponse(Promotion promotion) {
        PromotionResponse response = new PromotionResponse();
        response.setId(promotion.getId());
        response.setCode(promotion.getCode());
        response.setDescription(promotion.getDescription());
        response.setDiscountType(promotion.getDiscountType());
        response.setDiscountValue(promotion.getDiscountValue());
        response.setMaxDiscount(promotion.getMaxDiscount());
        response.setMinOrderValue(promotion.getMinOrderValue());
        response.setValidFrom(promotion.getValidFrom());
        response.setValidUntil(promotion.getValidUntil());
        response.setUsageLimit(promotion.getUsageLimit());
        response.setUsedCount(promotion.getUsedCount());
        response.setIsActive(promotion.getIsActive());
        response.setCreatedAt(promotion.getCreatedAt());
        return response;
    }
}
