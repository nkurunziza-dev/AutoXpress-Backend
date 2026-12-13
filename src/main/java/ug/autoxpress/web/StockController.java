package ug.autoxpress.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import ug.autoxpress.service.StockService;

@Controller
@RequestMapping("/stock")
public class StockController {
    private final StockService stock;
    public StockController(StockService stock) {
        this.stock = stock;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("batches", stock.listAvailable());
        return "stock/list";
    }
}
