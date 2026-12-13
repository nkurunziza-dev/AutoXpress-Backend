package ug.autoxpress.web;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ug.autoxpress.repository.MasterDataRepository;
import ug.autoxpress.service.MasterDataService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class MasterDataController {
    private final MasterDataService data;

    public MasterDataController(MasterDataService data) { this.data = data; }

    @GetMapping("/products")
    public List<MasterDataRepository.ProductOption> products() { return data.products(); }

    @PostMapping("/products")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> createProduct(@RequestBody MasterDataRepository.ProductRequest request) {
        data.createProduct(request);
        return Map.of("message", "Product created.");
    }

    @GetMapping("/customers")
    public List<MasterDataRepository.CustomerOption> customers() { return data.customers(); }

    @PostMapping("/customers")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> createCustomer(@RequestBody MasterDataRepository.CustomerRequest request) {
        data.createCustomer(request);
        return Map.of("message", "Customer created.");
    }
}
