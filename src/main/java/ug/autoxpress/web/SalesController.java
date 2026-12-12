package ug.autoxpress.web;

import org.springframework.web.bind.annotation.*;
import ug.autoxpress.repository.SaleRepository;
import ug.autoxpress.repository.SaleRequest;
import ug.autoxpress.service.DatabaseSaleService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sales")
public class SalesController {
    private final DatabaseSaleService sales;

    public SalesController(DatabaseSaleService sales) {
        this.sales = sales;
    }

    @GetMapping
    public List<SaleRepository.SaleSummary> list() { return sales.list(); }

    @GetMapping("/overdue")
    public List<SaleRepository.SaleSummary> overdue() { return sales.overdue(); }

    @PostMapping
    public SaleRepository.SaleSummary create(@RequestBody SaleRequest request) {
        return sales.create(request);
    }

    @PostMapping("/{saleId}/payments")
    public SaleRepository.SaleSummary recordPayment(@PathVariable long saleId,
                                                    @RequestBody PaymentRequest request) {
        return sales.recordPayment(saleId, request.amount());
    }

    public record PaymentRequest(BigDecimal amount) {}
}
