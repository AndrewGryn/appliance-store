package com.epam.rd.autocode.assessment.appliances.controller;


import com.epam.rd.autocode.assessment.appliances.aspect.Loggable;
import com.epam.rd.autocode.assessment.appliances.dto.ApplianceDTO;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import com.epam.rd.autocode.assessment.appliances.service.ManufacturerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/appliances")
@RequiredArgsConstructor
@Slf4j
public class ApplianceController {

    private final ApplianceService applianceService;
    private final ManufacturerService manufacturerService;




    @Loggable
    @GetMapping("/add")
    public String showAddForm(Model model) {
        log.info("🆕 Відкриття форми додавання приладу");
        model.addAttribute("appliance", new ApplianceDTO());
        model.addAttribute("manufacturers", manufacturerService.findAll());
        return "appliance/newAppliance";
    }


    @PostMapping("/add")
    public String addAppliance(
            @Valid @ModelAttribute("appliance") ApplianceDTO dto,
            BindingResult result,
            Model model
    ) {
        if (result.hasErrors()) {
            model.addAttribute("manufacturers", manufacturerService.findAll());
            return "appliance/newAppliance";
        }

        applianceService.save(dto);
        return "redirect:/appliances";
    }


    @GetMapping("/edit/{id}")
    public String editAppliance(@PathVariable Long id, Model model) {
        ApplianceDTO appliance = applianceService.findById(id);
        model.addAttribute("appliance", appliance);
        model.addAttribute("manufacturers", manufacturerService.findAll());
        return "appliance/newAppliance";
    }


    @PostMapping("/edit/{id}")
    public String updateAppliance(
            @PathVariable Long id,
            @Valid @ModelAttribute("appliance") ApplianceDTO dto,
            BindingResult result,
            Model model
    ) {
        if (result.hasErrors()) {
            model.addAttribute("manufacturers", manufacturerService.findAll());
            return "appliance/newAppliance";
        }

        dto.setId(id);
        applianceService.save(dto);
        return "redirect:/appliances";
    }


    @GetMapping("/delete/{id}")
    public String deleteAppliance(@PathVariable Long id) {
        applianceService.delete(id);
        return "redirect:/appliances";
    }

    @GetMapping
    @Loggable
    public String listAppliances(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "5") int size,
            @RequestParam(value = "sortField", defaultValue = "name") String sortField,
            @RequestParam(value = "sortDir", defaultValue = "asc") String sortDir,
            Model model) {
        log.info("📋 Відображення списку приладів");
        Page<ApplianceDTO> pageResult = applianceService.searchAppliances(keyword, page, size, sortField, sortDir);

        model.addAttribute("appliances", pageResult.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", pageResult.getTotalPages());
        model.addAttribute("totalItems", pageResult.getTotalElements());
        model.addAttribute("sortField", sortField);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("reverseSortDir", sortDir.equals("asc") ? "desc" : "asc");
        model.addAttribute("keyword", keyword);

        return "appliance/appliances";
    }
}
