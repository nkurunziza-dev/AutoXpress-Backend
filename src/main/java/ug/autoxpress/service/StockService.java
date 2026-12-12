package ug.autoxpress.service;

import org.springframework.stereotype.Service;
import ug.autoxpress.repository.StockBatchRepository;
import ug.autoxpress.repository.StockBatchView;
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
}
