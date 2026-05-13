package com.re.controller;

import com.re.dto.ReservationDTO;
import com.re.entity.Product;
import com.re.entity.Reservation;
import com.re.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.stream.Collectors;

@Controller
public class CartController {

    @Autowired
    private CartService cartService;

    @GetMapping("/")
    public String index(Model model) {
        List<Product> products = cartService.getAllActiveProducts();
        model.addAttribute("products", products);
        return "index";
    }

    @PostMapping("/checkout")
    public String checkout(@RequestParam Long productId,
                           @RequestParam Integer quantity,
                           RedirectAttributes redirectAttributes) {
        try {
            Reservation reservation = cartService.checkout(productId, quantity);
            redirectAttributes.addFlashAttribute("success",
                    "Đã tạm giữ hàng thành công! Mã đơn: #" + reservation.getId()
                            + ". Vui lòng thanh toán trong 15 phút.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/reservations";
    }

    @GetMapping("/reservations")
    public String reservations(Model model) {
        List<ReservationDTO> reservations = cartService.getAllReservations()
                .stream()
                .map(ReservationDTO::fromEntity)
                .collect(Collectors.toList());
        model.addAttribute("reservations", reservations);
        return "reservations";
    }

    @PostMapping("/pay/{id}")
    public String pay(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            cartService.confirmPayment(id);
            redirectAttributes.addFlashAttribute("success",
                    "Thanh toán thành công! Đơn hàng #" + id + " đã hoàn tất.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/reservations";
    }

    @PostMapping("/cancel/{id}")
    public String cancel(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            cartService.cancelReservation(id);
            redirectAttributes.addFlashAttribute("success",
                    "Đã hủy đơn hàng #" + id + " và hoàn kho thành công.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/reservations";
    }
}
