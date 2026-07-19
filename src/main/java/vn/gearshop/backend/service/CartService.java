package vn.gearshop.backend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gearshop.backend.dto.request.CartRequest;
import vn.gearshop.backend.dto.response.CartItemResponse;
import vn.gearshop.backend.dto.response.CartResponse;
import vn.gearshop.backend.entity.*;
import vn.gearshop.backend.repository.*;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class CartService {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Transactional
    public String addToCart(CartRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy User!"));

        Cart cart = cartRepository.findByUserId(user.getId()).orElseGet(() -> {
            Cart newCart = new Cart();
            newCart.setUser(user);
            return cartRepository.save(newCart);
        });

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Sản phẩm!"));

        int addQuantity = request.getQuantity() == null ? 1 : request.getQuantity();

        if (addQuantity <= 0) {
            throw new RuntimeException("Số lượng phải lớn hơn 0!");
        }

        Optional<CartItem> existingItem = cart.getCartItems() != null
                ? cart.getCartItems().stream()
                    .filter(item -> item.getProduct() != null)
                    .filter(item -> item.getProduct().getId().equals(product.getId()))
                    .findFirst()
                : Optional.empty();

        int expectedQuantity = addQuantity;

        if (existingItem.isPresent()) {
            expectedQuantity += existingItem.get().getQuantity();
        }

        validateStock(product, expectedQuantity);

        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            item.setQuantity(expectedQuantity);
            cartItemRepository.saveAndFlush(item);
        } else {
            CartItem newItem = new CartItem();
            newItem.setCart(cart);
            newItem.setProduct(product);
            newItem.setQuantity(addQuantity);
            cartItemRepository.saveAndFlush(newItem);
        }

        return "Thành công: Đã thêm sản phẩm vào giỏ hàng của " + user.getUsername() + "!";
    }

    public CartResponse getCartByUserId(Long userId) {
        Optional<Cart> optionalCart = cartRepository.findByUserId(userId);

        if (optionalCart.isEmpty()) {
            return CartResponse.builder()
                    .cartId(null)
                    .items(Collections.emptyList())
                    .totalPrice(BigDecimal.ZERO)
                    .build();
        }

        Cart cart = optionalCart.get();

        if (cart.getCartItems() == null || cart.getCartItems().isEmpty()) {
            return CartResponse.builder()
                    .cartId(cart.getId())
                    .items(Collections.emptyList())
                    .totalPrice(BigDecimal.ZERO)
                    .build();
        }

        List<CartItemResponse> itemResponses = cart.getCartItems().stream()
                .filter(item -> item.getProduct() != null)
                .map(item -> {
                    BigDecimal price = item.getProduct().getPrice();
                    BigDecimal subTotal = price.multiply(new BigDecimal(item.getQuantity()));

                    return CartItemResponse.builder()
                            .productId(item.getProduct().getId())
                            .productName(item.getProduct().getName())
                            .imageUrl(item.getProduct().getImageUrl())
                            .unitPrice(price)
                            .quantity(item.getQuantity())
                            .subTotal(subTotal)
                            .build();
                })
                .toList();

        BigDecimal totalCartPrice = itemResponses.stream()
                .map(CartItemResponse::getSubTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return CartResponse.builder()
                .cartId(cart.getId())
                .items(itemResponses)
                .totalPrice(totalCartPrice)
                .build();
    }

    @Transactional
    public String updateCartItem(Long userId, Long productId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            return removeCartItem(userId, productId);
        }

        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Giỏ hàng không tồn tại!"));

        CartItem item = findItem(cart, productId);

        validateStock(item.getProduct(), quantity);

        item.setQuantity(quantity);

        cartItemRepository.saveAndFlush(item);

        return "Đã cập nhật số lượng sản phẩm trong giỏ hàng!";
    }

    @Transactional
    public String removeCartItem(Long userId, Long productId) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Giỏ hàng không tồn tại!"));

        CartItem item = findItem(cart, productId);

        // Quan trọng: xóa khỏi collection trước rồi mới xóa trong repository
        // để Hibernate không giữ item cũ trong cart.getCartItems().
        if (cart.getCartItems() != null) {
            cart.getCartItems().remove(item);
        }

        cartItemRepository.delete(item);
        cartItemRepository.flush();

        return "Đã xóa sản phẩm khỏi giỏ hàng!";
    }

    @Transactional
    public String deleteCartItemById(Long cartItemId) {
        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm trong giỏ hàng!"));

        Cart cart = cartItem.getCart();

        if (cart != null && cart.getCartItems() != null) {
            cart.getCartItems().remove(cartItem);
        }

        cartItemRepository.delete(cartItem);
        cartItemRepository.flush();

        return "Đã xóa sản phẩm khỏi giỏ hàng!";
    }

    private CartItem findItem(Cart cart, Long productId) {
        if (cart.getCartItems() == null || cart.getCartItems().isEmpty()) {
            throw new RuntimeException("Giỏ hàng đang trống!");
        }

        return cart.getCartItems().stream()
                .filter(item -> item.getProduct() != null)
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Sản phẩm không có trong giỏ hàng!"));
    }

    private void validateStock(Product product, int quantity) {
        if (product == null) {
            throw new RuntimeException("Không tìm thấy sản phẩm!");
        }

        if (product.getStockQuantity() == null || quantity > product.getStockQuantity()) {
            throw new RuntimeException("Rất tiếc, kho không đủ hàng! Sản phẩm này chỉ còn lại "
                    + (product.getStockQuantity() == null ? 0 : product.getStockQuantity()) + " chiếc.");
        }
    }
}
