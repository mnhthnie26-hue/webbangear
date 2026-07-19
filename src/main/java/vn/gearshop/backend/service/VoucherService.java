package vn.gearshop.backend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vn.gearshop.backend.entity.Voucher;
import vn.gearshop.backend.repository.VoucherRepository;

import java.util.List;

@Service
public class VoucherService {

    @Autowired private VoucherRepository voucherRepository;

    public Voucher createVoucher(Voucher voucher) {
        return voucherRepository.save(voucher);
    }

    public List<Voucher> getAllVouchers() {
        return voucherRepository.findAll();
    }

    public Voucher updateVoucher(Long id, Voucher voucherDetails) {
        Voucher voucher = voucherRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy voucher!"));
        voucher.setCode(voucherDetails.getCode());
        voucher.setDiscountType(voucherDetails.getDiscountType());
        voucher.setDiscountValue(voucherDetails.getDiscountValue());
        voucher.setExpirationDate(voucherDetails.getExpirationDate());
        voucher.setMinOrderValue(voucherDetails.getMinOrderValue());
        voucher.setActive(voucherDetails.isActive());
        return voucherRepository.save(voucher);
    }

    public void deleteVoucher(Long id) {
        if (!voucherRepository.existsById(id)) {
            throw new RuntimeException("Không tìm thấy voucher!");
        }
        voucherRepository.deleteById(id);
    }
}
