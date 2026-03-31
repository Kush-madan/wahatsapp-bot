package com.whatsapp.whatsapp_bot.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.whatsapp.whatsapp_bot.service.ChatbotService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final ChatbotService chatbotService;

    @GetMapping("/")
    public String renderDashboard(Model model) {
        model.addAttribute("interactions", chatbotService.getRecentInteractions());
        return "dashboard";
    }
}
