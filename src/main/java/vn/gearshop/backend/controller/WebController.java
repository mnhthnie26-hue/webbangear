package vn.gearshop.backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import vn.gearshop.backend.entity.Product;
import vn.gearshop.backend.repository.*;
import vn.gearshop.backend.service.CartService;
import vn.gearshop.backend.service.OrderService;

import java.util.List;
import java.util.stream.Collectors;

@Controller
public class WebController {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private VoucherRepository voucherRepository;

    @Autowired
    private OrderService orderService;

    @Autowired
    private CartService cartService;

    @GetMapping("/")
    public String defaultPage() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @GetMapping("/index")
    public String homePage(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String group,
            Model model
    ) {
        List<Product> products;

        if (keyword != null && !keyword.trim().isEmpty()) {
            products = productRepository.findByNameContainingIgnoreCase(keyword.trim());
            model.addAttribute("keyword", keyword);
            model.addAttribute("currentGroup", "");
            model.addAttribute("pageTitle", "Kết quả tìm kiếm: " + keyword);
        } else {
            products = productRepository.findAll();
            model.addAttribute("keyword", "");
        }

        if (group != null && !group.trim().isEmpty()) {
            String groupName = group.trim();

            products = products.stream()
                    .filter(product -> product.getCategory() != null)
                    .filter(product -> product.getCategory().getParent() != null)
                    .filter(product -> product.getCategory().getParent().getName().equalsIgnoreCase(groupName))
                    .collect(Collectors.toList());

            model.addAttribute("currentGroup", groupName);
            model.addAttribute("pageTitle", groupName);
        } else if (keyword == null || keyword.trim().isEmpty()) {
            model.addAttribute("currentGroup", "");
            model.addAttribute("pageTitle", "Sản phẩm mới nhất");
        }

        model.addAttribute("products", products);
        model.addAttribute("categories", categoryRepository.findAll());

        return "index";
    }

    @GetMapping("/shop")
    public String shopPage() {
        return "shop";
    }

    @GetMapping("/detail/{id}")
    public String productDetail(@PathVariable Long id, Model model) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm"));

        model.addAttribute("product", product);

        return "detail";
    }

    @GetMapping("/cart")
    public String cartPage(Model model) {
        try {
            var cartResponse = cartService.getCartByUserId(1L);
            model.addAttribute("cart", cartResponse);
        } catch (Exception e) {
            model.addAttribute("error", "Giỏ hàng của bạn đang trống!");
        }

        return "cart";
    }

    @GetMapping("/checkout")
    public String checkoutPage(Model model) {
        try {
            var cartResponse = cartService.getCartByUserId(1L);
            model.addAttribute("cart", cartResponse);
        } catch (Exception e) {
            return "redirect:/cart";
        }

        return "checkout";
    }

    @GetMapping("/order-history")
    public String orderHistoryPage() {
        return "order-history";
    }

    @GetMapping("/admin/dashboard")
    public String dashboardPage() {
        return "dashboard";
    }

    @GetMapping("/profile")
    public String profilePage() {
        return "profile";
    }
}