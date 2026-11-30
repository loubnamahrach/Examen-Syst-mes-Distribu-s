package ma.enset.analyticsservice.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemDTO {
    private String id;
    private String productId;
    private int quantity;
    private double unitPrice;
    private double discount;

    public double calculateTotal() {
        return (unitPrice * quantity) * (1 - (discount / 100.0));
    }
}
