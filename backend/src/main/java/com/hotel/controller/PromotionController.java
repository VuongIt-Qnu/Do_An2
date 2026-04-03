package com.hotel.controller;

import com.hotel.dto.PromotionRequest;
import com.hotel.dto.PromotionResponse;
import com.hotel.service.PromotionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/promotions")
@CrossOrigin(origins = "*")
public class PromotionController {

    private final PromotionService promotionService;

    public PromotionController(PromotionService promotionService) {
        this.promotionService = promotionService;
    }

    /**
     * GET /api/promotions/active - Lấy tất cả promotion đang hoạt động
     */
    @GetMapping("/active")
    public ResponseEntity<List<PromotionResponse>> getActivePromotions() {
        List<PromotionResponse> promotions = promotionService.getActivePromotions();
        return ResponseEntity.ok(promotions);
    }

    /**
     * GET /api/promotions/all - Lấy tất cả promotion (Admin only)
     */
    @GetMapping("/all")
    public ResponseEntity<List<PromotionResponse>> getAllPromotions() {
        List<PromotionResponse> promotions = promotionService.getAllPromotions();
        return ResponseEntity.ok(promotions);
    }

    /**
     * POST /api/promotions/validate - Kiểm tra promotion code
     */
    @PostMapping("/validate")
    public ResponseEntity<PromotionResponse> validatePromotion(
            @RequestParam String code,
            @RequestParam Double totalPrice) {
        PromotionResponse response = promotionService.validateAndApplyPromotion(code, totalPrice);
        return ResponseEntity.ok(response);
    }

    /**
     * POST /api/promotions/calculate-discount - Tính toán giảm giá
     */
    @PostMapping("/calculate-discount")
    public ResponseEntity<Double> calculateDiscount(
            @RequestParam String code,
            @RequestParam Double totalPrice) {
        Double discount = promotionService.calculateDiscount(code, totalPrice);
        return ResponseEntity.ok(discount);
    }

    /**
     * POST /api/promotions - Tạo promotion (Admin only)
     */
    @PostMapping
    public ResponseEntity<PromotionResponse> createPromotion(@Valid @RequestBody PromotionRequest request) {
        PromotionResponse response = promotionService.createPromotion(request);
        return ResponseEntity.ok(response);
    }

    /**
     * PUT /api/promotions/{id} - Cập nhật promotion (Admin only)
     */
    @PutMapping("/{id}")
    public ResponseEntity<PromotionResponse> updatePromotion(
            @PathVariable Long id,
            @Valid @RequestBody PromotionRequest request) {
        PromotionResponse response = promotionService.updatePromotion(id, request);
        return ResponseEntity.ok(response);
    }

    /**
     * DELETE /api/promotions/{id} - Xóa promotion (Admin only)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePromotion(@PathVariable Long id) {
        promotionService.deletePromotion(id);
        return ResponseEntity.ok("Khuyến mãi đã được xóa thành công");
    }
}
