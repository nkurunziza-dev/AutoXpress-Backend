package ug.autoxpress.web;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ug.autoxpress.repository.ReceiveBatchRequest;
import ug.autoxpress.repository.StockBatchView;
import ug.autoxpress.service.StockService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stock/batches")
public class StockApiController {
    private final StockService stock;

    public StockApiController(StockService stock) { this.stock = stock; }

    @GetMapping
    public List<StockBatchView> list() { return stock.listAvailable(); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> receive(@RequestBody ReceiveBatchRequest request) {
        stock.receive(request);
        return Map.of("message", "Stock batch received.");
    }
}
