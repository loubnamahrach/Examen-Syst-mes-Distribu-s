package ma.enset.analyticsservice.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderEvent {
    private String id;
    private Instant orderDate;
    private Instant deliveryDate;
    private String deliveryAddress;
    private String status;
    private String customerId;
    private List<OrderItemDTO> orderItems;

    public double computeTotalAmount() {
        if (orderItems == null || orderItems.isEmpty()) {
            return 0.0;
        }
        return orderItems.stream()
                .mapToDouble(OrderItemDTO::calculateTotal)
                .sum();
    }
}
