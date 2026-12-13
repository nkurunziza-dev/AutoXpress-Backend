package ug.autoxpress.service;

import org.springframework.stereotype.Service;
import ug.autoxpress.repository.StockBatchRepository;
import ug.autoxpress.repository.StockBatchView;
import ug.autoxpress.repository.ReceiveBatchRequest;
import java.util.List;

@Service
public class StockService {
    private final StockBatchRepository batches;

    public StockService(StockBatchRepository batches) {
        this.batches = batches;
    }

    public List<StockBatchView> listAvailable() {
        return batches.findAvailable();
    }

    public void receive(ReceiveBatchRequest request) {
        if (request == null || request.sku() == null || request.sku().isBlank())
            throw new IllegalArgumentException("SKU is required.");
        if (request.importDate() == null) throw new IllegalArgumentException("Import date is required.");
        if (request.quantity() < 1) throw new IllegalArgumentException("Quantity must be positive.");
        if (request.unitCost() == null || request.unitCost().signum() < 0)
            throw new IllegalArgumentException("Unit cost must be zero or greater.");
        if (request.resalePrice() == null || request.resalePrice().signum() < 0)
            throw new IllegalArgumentException("Resale price must be zero or greater.");
        String sku = request.sku().trim();
        if (!batches.productExists(sku))
            throw new IllegalArgumentException("Product SKU " + sku + " does not exist. Add the product before receiving its stock.");
        batches.receiveBatch(new ReceiveBatchRequest(sku, request.importDate(),
                request.originCountry(), request.quantity(), request.unitCost(), request.resalePrice()));
    }
}
