package com.fx.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Stable extensionless routes for static pages.
 */
@Controller
public class PageController {

    @GetMapping("/history")
    public String historyPage() {
        return "forward:/history.html";
    }
}
