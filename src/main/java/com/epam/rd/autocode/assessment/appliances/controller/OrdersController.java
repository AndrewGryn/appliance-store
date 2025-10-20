package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.aspect.Loggable;
import com.epam.rd.autocode.assessment.appliances.dto.OrderDTO;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import com.epam.rd.autocode.assessment.appliances.service.EmployeeService;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Slf4j
@Controller
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrdersController {

    private final OrderService orderService;
    private final ClientService clientService;
    private final EmployeeService employeeService;


    @Loggable
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE','CLIENT')")
    public String listOrders(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "5") int size,
            @RequestParam(value = "sortField", defaultValue = "id") String sortField,
            @RequestParam(value = "sortDir", defaultValue = "asc") String sortDir,
            Model model
    ) {
        log.info("📄 Відображення списку ордерів (keyword = {})", keyword);

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortField).ascending()
                : Sort.by(sortField).descending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<OrderDTO> orderPage = orderService.findAllPaged(keyword, pageable);

        model.addAttribute("orders", orderPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", orderPage.getTotalPages());
        model.addAttribute("totalItems", orderPage.getTotalElements());
        model.addAttribute("sortField", sortField);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("reverseSortDir", sortDir.equals("asc") ? "desc" : "asc");
        model.addAttribute("keyword", keyword);

        return "order/orders";
    }


    @Loggable
    @GetMapping("/add")
    @PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE','CLIENT')")
    public String showAddForm(Model model) {
        log.info("🆕 Відкриття форми нового замовлення");
        model.addAttribute("order", new OrderDTO());
        model.addAttribute("clients", clientService.findAll());
        model.addAttribute("employees", employeeService.findAll());
        return "order/newOrder";
    }


    @Loggable
    @PostMapping("/add")
    @PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE','CLIENT')")
    public String saveOrder(
            @Valid @ModelAttribute("order") OrderDTO orderDTO,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (result.hasErrors()) {
            log.warn("⚠️ Помилка при створенні замовлення: {}", result.getAllErrors());
            model.addAttribute("clients", clientService.findAll());
            model.addAttribute("employees", employeeService.findAll());
            return "order/newOrder";
        }

        orderDTO.setApproved(false); // за замовчуванням не підтверджене
        orderService.save(orderDTO);

        redirectAttributes.addFlashAttribute("success", "✅ Замовлення успішно створено!");
        return "redirect:/orders";
    }


    @Loggable
    @GetMapping("/edit/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE','CLIENT')")
    public String showEditForm(@PathVariable Long id, Model model) {
        log.info("✏️ Відкриття форми редагування замовлення ID = {}", id);
        OrderDTO order = orderService.findById(id);
        model.addAttribute("order", order);
        model.addAttribute("clients", clientService.findAll());
        model.addAttribute("employees", employeeService.findAll());
        return "order/editOrder";
    }


    @Loggable
    @PostMapping("/edit/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE','CLIENT')")
    public String updateOrder(
            @PathVariable Long id,
            @Valid @ModelAttribute("order") OrderDTO orderDTO,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (result.hasErrors()) {
            model.addAttribute("clients", clientService.findAll());
            model.addAttribute("employees", employeeService.findAll());
            return "order/editOrder";
        }

        orderDTO.setId(id);
        orderService.save(orderDTO);
        redirectAttributes.addFlashAttribute("success", "✏️ Замовлення оновлено!");
        return "redirect:/orders";
    }


    @Loggable
    @GetMapping("/delete/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE','CLIENT')")
    public String deleteOrder(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        log.info("🗑️ Видалення замовлення ID = {}", id);
        orderService.delete(id);
        redirectAttributes.addFlashAttribute("success", "🗑️ Замовлення видалено!");
        return "redirect:/orders";
    }


    @Loggable
    @PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE')")
    @GetMapping("/approve/{id}")
    public String approveOrder(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            orderService.approveOrder(id);
            redirectAttributes.addFlashAttribute("success", "✅ Замовлення підтверджено!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "❌ Не вдалося підтвердити замовлення.");
        }
        return "redirect:/orders";
    }
}