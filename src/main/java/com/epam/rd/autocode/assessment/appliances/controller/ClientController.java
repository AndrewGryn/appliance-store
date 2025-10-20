package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.aspect.Loggable;
import com.epam.rd.autocode.assessment.appliances.dto.ClientDTO;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Slf4j
@Controller
@RequestMapping("/clients")
@RequiredArgsConstructor
public class ClientController {

    private final ClientService clientService;


    @GetMapping
    @Loggable
    public String listClients(Model model) {
        log.info("🔍 Відображення списку клієнтів");
        model.addAttribute("clients", clientService.findAll());
        return "client/clients"; // templates/client/clients.html
    }


    @Loggable
    @GetMapping("/add")
    public String newClientForm(Model model) {
        log.info("🆕 Відкриття форми додавання клієнта");
        model.addAttribute("client", new ClientDTO());
        return "client/newClient"; // templates/client/newClient.html
    }


    @Loggable
    @PostMapping("/add")
    public String saveClient(
            @Valid @ModelAttribute("client") ClientDTO clientDTO,
            BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            log.warn("⚠️ Помилка при додаванні клієнта");
            return "client/newClient";
        }

        clientService.save(clientDTO);
        log.info("✅ Клієнт збережений: {}", clientDTO.getName());
        return "redirect:/clients";
    }


    @Loggable
    @GetMapping("/{id}/edit")
    public String editClientForm(@PathVariable Long id, Model model) {
        log.info("✏️ Редагування клієнта з ID {}", id);
        ClientDTO client = clientService.findById(id);
        model.addAttribute("client", client);
        return "client/newClient"; // використовує ту ж форму для редагування
    }


    @Loggable
    @PostMapping("/{id}/edit")
    public String updateClient(
            @PathVariable Long id,
            @Valid @ModelAttribute("client") ClientDTO clientDTO,
            BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            log.warn("⚠️ Помилка при оновленні клієнта ID {}", id);
            return "client/newClient";
        }

        clientDTO.setId(id);
        clientService.update(clientDTO);
        log.info("✅ Клієнт оновлений ID {}", id);
        return "redirect:/clients";
    }


    @Loggable
    @GetMapping("/{id}/delete")
    public String deleteClient(@PathVariable Long id) {
        log.warn("🗑 Видалення клієнта ID {}", id);
        clientService.deleteById(id);
        return "redirect:/clients";
    }
}