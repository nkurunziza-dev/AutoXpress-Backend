package ug.autoxpress.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ug.autoxpress.repository.MasterDataRepository;

import java.util.List;
import java.util.Set;

@Service
public class MasterDataService {
    private static final Set<String> PRODUCT_TYPES = Set.of("TIRE", "SPARE_PART");
    private static final Set<String> CUSTOMER_TYPES = Set.of("INDIVIDUAL", "ORGANIZATION");
    private final MasterDataRepository data;

    public MasterDataService(MasterDataRepository data) { this.data = data; }

    public List<MasterDataRepository.ProductOption> products() { return data.findProducts(); }
    public List<MasterDataRepository.CustomerOption> customers() { return data.findCustomers(); }

    @Transactional
    public void createProduct(MasterDataRepository.ProductRequest request) {
        if (request == null) throw new IllegalArgumentException("Enter product details.");
        String sku = required(request.sku(), "SKU").toUpperCase();
        String type = required(request.productType(), "Product type").toUpperCase();
        String name = required(request.name(), "Product name");
        if (!PRODUCT_TYPES.contains(type)) throw new IllegalArgumentException("Product type must be TIRE or SPARE_PART.");
        if (request.tireCondition() != null && !request.tireCondition().isBlank()) {
            String condition = request.tireCondition().trim().toUpperCase();
            if (!Set.of("NEW", "USED").contains(condition))
                throw new IllegalArgumentException("Tire condition must be NEW or USED.");
            request = new MasterDataRepository.ProductRequest(sku, type, name, request.brand(), request.tireSize(),
                    condition, request.vehicleFit(), request.partNumber(), request.compatibleMake());
        } else {
            request = new MasterDataRepository.ProductRequest(sku, type, name, request.brand(), request.tireSize(),
                    null, request.vehicleFit(), request.partNumber(), request.compatibleMake());
        }
        if (data.productExists(sku)) throw new IllegalArgumentException("SKU already exists: " + sku);
        request = new MasterDataRepository.ProductRequest(sku, type, name, request.brand(), request.tireSize(),
                request.tireCondition(), request.vehicleFit(), request.partNumber(), request.compatibleMake());
        data.insertProduct(request);
    }

    @Transactional
    public void createCustomer(MasterDataRepository.CustomerRequest request) {
        if (request == null) throw new IllegalArgumentException("Enter customer details.");
        String id = required(request.customerId(), "Customer ID").toUpperCase();
        String type = required(request.customerType(), "Customer type").toUpperCase();
        String name = required(request.displayName(), "Customer name");
        if (!CUSTOMER_TYPES.contains(type))
            throw new IllegalArgumentException("Customer type must be INDIVIDUAL or ORGANIZATION.");
        if (request.creditLimit() != null && request.creditLimit().signum() < 0)
            throw new IllegalArgumentException("Credit limit cannot be negative.");
        if (data.customerExists(id)) throw new IllegalArgumentException("Customer ID already exists: " + id);
        data.insertCustomer(new MasterDataRepository.CustomerRequest(id, type, name,
                request.phone(), request.tin(), request.creditLimit()));
    }

    private String required(String value, String label) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(label + " is required.");
        return value.trim();
    }
}
