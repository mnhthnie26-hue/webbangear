package vn.gearshop.backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import vn.gearshop.backend.dto.request.CartRequest;
import vn.gearshop.backend.dto.response.CartResponse;
import vn.gearshop.backend.service.CartService;

@RestController
@RequestMapping("/api/cart")
@CrossOrigin(origins = "*")
public class CartController {

    @Autowired
    private CartService cartService;

    @PostMapping("/add")
    public String addToCart(@RequestBody CartRequest request) {
        return cartService.addToCart(request);
    }

    @GetMapping("/{userId}")
    public CartResponse getCart(@PathVariable Long userId) {
        return cartService.getCartByUserId(userId);
    }

    @PutMapping("/{userId}/items/{productId}")
    public String updateCartItem(
            @PathVariable Long userId,
            @PathVariable Long productId,
            @RequestBody CartRequest request
    ) {
        return cartService.updateCartItem(userId, productId, request.getQuantity());
    }

    // Xóa sản phẩm khỏi giỏ bằng productId
    // Frontend hiện đang dùng: DELETE /api/cart/{userId}/items/{productId}
    @DeleteMapping("/{userId}/items/{productId}")
    public String removeCartItem(
            @PathVariable Long userId,
            @PathVariable Long productId
    ) {
        return cartService.removeCartItem(userId, productId);
    }

    // API dự phòng: xóa bằng cartItemId nếu sau này bạn muốn dùng item.id
    @DeleteMapping("/item/{cartItemId}")
    public String deleteCartItemById(@PathVariable Long cartItemId) {
        return cartService.deleteCartItemById(cartItemId);
    }
}
