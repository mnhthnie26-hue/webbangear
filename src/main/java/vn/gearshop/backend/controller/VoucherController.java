package vn.gearshop.backend.controller;

import org.springframework.web.bind.annotation.*;
import vn.gearshop.backend.entity.DiscountType;
import vn.gearshop.backend.entity.Voucher;
import vn.gearshop.backend.repository.VoucherRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/vouchers")
@CrossOrigin(origins = "*")
public class VoucherController {

    private final VoucherRepository voucherRepository;

    public VoucherController(VoucherRepository voucherRepository) {
        this.voucherRepository = voucherRepository;
    }

    @GetMapping
    public List<Map<String, Object>> getAllVouchers() {
        return voucherRepository.findAll()
                .stream()
                .map(this::toMap)
                .toList();
    }

    @GetMapping("/{id}")
    public Map<String, Object> getVoucherById(@PathVariable Long id) {
        Voucher voucher = voucherRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy mã giảm giá"));

        return toMap(voucher);
    }

    @PostMapping
    public Map<String, Object> createVoucher(@RequestBody Map<String, Object> request) {
        Voucher voucher = new Voucher();

        fillVoucherFromRequest(voucher, request);

        Voucher saved = voucherRepository.save(voucher);

        return toMap(saved);
    }

    @PutMapping("/{id}")
    public Map<String, Object> updateVoucher(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request
    ) {
        Voucher voucher = voucherRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy mã giảm giá"));

        fillVoucherFromRequest(voucher, request);

        Voucher saved = voucherRepository.save(voucher);

        return toMap(saved);
    }

    @DeleteMapping("/{id}")
    public String deleteVoucher(@PathVariable Long id) {
        if (!voucherRepository.existsById(id)) {
            throw new RuntimeException("Không tìm thấy mã giảm giá");
        }

        voucherRepository.deleteById(id);

        return "Đã xóa mã giảm giá thành công";
    }

    private void fillVoucherFromRequest(Voucher voucher, Map<String, Object> request) {
        String code = getString(request, "code").trim().toUpperCase();

        if (code.isBlank()) {
            throw new RuntimeException("Mã giảm giá không được để trống");
        }

        voucher.setCode(code);

        String typeText = getString(request, "discountType").trim().toUpperCase();

        if (typeText.equals("PERCENT")) {
            typeText = "PERCENTAGE";
        }

        if (typeText.equals("AMOUNT")) {
            typeText = "FIXED_AMOUNT";
        }

        voucher.setDiscountType(DiscountType.valueOf(typeText));

        voucher.setDiscountValue(getBigDecimal(request, "discountValue"));
        voucher.setMinOrderValue(getBigDecimal(request, "minOrderValue"));

        String expirationText = getString(request, "expirationDate");

        if (expirationText == null || expirationText.isBlank()) {
            throw new RuntimeException("Ngày hết hạn không được để trống");
        }

        voucher.setExpirationDate(LocalDateTime.parse(expirationText));

        Object activeValue = request.get("active");

        if (activeValue == null) {
            voucher.setActive(true);
        } else {
            voucher.setActive(Boolean.parseBoolean(activeValue.toString()));
        }
    }

    private Map<String, Object> toMap(Voucher voucher) {
        Map<String, Object> map = new HashMap<>();

        map.put("id", voucher.getId());
        map.put("code", voucher.getCode());
        map.put("discountType", voucher.getDiscountType() == null ? null : voucher.getDiscountType().name());
        map.put("discountValue", voucher.getDiscountValue());
        map.put("minOrderValue", voucher.getMinOrderValue());
        map.put("expirationDate", voucher.getExpirationDate());
        map.put("active", voucher.isActive());

        return map;
    }

    private String getString(Map<String, Object> request, String key) {
        Object value = request.get(key);
        return value == null ? "" : value.toString();
    }

    private BigDecimal getBigDecimal(Map<String, Object> request, String key) {
        Object value = request.get(key);

        if (value == null || value.toString().isBlank()) {
            return BigDecimal.ZERO;
        }

        return new BigDecimal(value.toString());
    }
}