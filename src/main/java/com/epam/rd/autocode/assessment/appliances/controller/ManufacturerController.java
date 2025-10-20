package com.epam.rd.autocode.assessment.appliances.controller;
import com.epam.rd.autocode.assessment.appliances.aspect.Loggable;
import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerDTO;
import com.epam.rd.autocode.assessment.appliances.service.ManufacturerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Slf4j
@Controller
@RequestMapping("/manufacturers")
@RequiredArgsConstructor
public class ManufacturerController {

    private final ManufacturerService manufacturerService;


    @Loggable
    @GetMapping
    public String listManufacturers(Model model) {
        log.info("🏭 Відображення списку виробників");
        model.addAttribute("manufacturers", manufacturerService.findAll());
        return "manufacture/manufacturers"; // ✅ шаблон у templates/manufacture/manufacturers.html
    }


    @Loggable
    @GetMapping("/add")
    public String showAddForm(Model model) {
        log.info("🆕 Відкриття форми нового виробника");
        model.addAttribute("manufacturer", new ManufacturerDTO());
        return "manufacture/newManufacturer"; // ✅ templates/manufacture/newManufacturer.html
    }


    @PostMapping("/add")
    @Loggable
    public String addManufacturer(
            @Valid @ModelAttribute("manufacturer") ManufacturerDTO dto,
            BindingResult result) {

        if (result.hasErrors()) {
            log.warn("⚠️ Помилка при створенні виробника");
            return "manufacture/newManufacturer";
        }

        manufacturerService.save(dto);
        return "redirect:/manufacturers";
    }


    @GetMapping("/edit/{id}")
    public String newManufacturer(@PathVariable Long id, Model model) {
        ManufacturerDTO manufacturer = manufacturerService.findById(id);
        model.addAttribute("manufacturer", manufacturer);
        return "manufacture/newManufacturer"; // ✅ templates/manufacture/newManufacturer.html
    }


    @PostMapping("/edit/{id}")
    public String updateManufacturer(
            @PathVariable Long id,
            @Valid @ModelAttribute("manufacturer") ManufacturerDTO dto,
            BindingResult result) {

        if (result.hasErrors()) {
            return "manufacture/newManufacturer";
        }

        dto.setId(id);
        manufacturerService.save(dto);
        return "redirect:/manufacturers";
    }


    @GetMapping("/delete/{id}")
    public String deleteManufacturer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            manufacturerService.delete(id);
            redirectAttributes.addFlashAttribute("success", "✅ Виробника успішно видалено!");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "❌ Помилка при видаленні виробника.");
        }
        return "redirect:/manufacturers";
    }
}