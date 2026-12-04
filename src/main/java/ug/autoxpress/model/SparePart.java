package ug.autoxpress.model;

import java.math.BigDecimal;

/** DAY 3 - a SparePart IS-A Product, imported from Japan, Kenya or China. */
public class SparePart extends Product {

    private final String partNumber;
    private final String compatibleMake;   // e.g. "Toyota"
    private final String originCountry;    // e.g. "Japan"

    public SparePart(String sku, String name, String partNumber, String compatibleMake,
                     String originCountry, BigDecimal unitPrice, int quantityInStock) {
        super(sku, name, unitPrice, quantityInStock);
        this.partNumber = partNumber;
        this.compatibleMake = compatibleMake;
        this.originCountry = originCountry;
    }

    public String getPartNumber() { return partNumber; }
    public String getCompatibleMake() { return compatibleMake; }
    public String getOriginCountry() { return originCountry; }

    @Override
    public String describe() {
        return "%s for %s, part %s from %s (%s)"
                .formatted(getName(), compatibleMake, partNumber, originCountry, getSku());
    }

    @Override
    public String category() {
        return "SPARE_PART";
    }
}
