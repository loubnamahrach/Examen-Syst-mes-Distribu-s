package ma.enset.orderservice.commands.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.enset.orderservice.common.OrderItemDTO;

import java.time.Instant;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrderRequestDTO {
    private String customerId;
    private Instant deliveryDate;
    private String deliveryAddress;
    private List<OrderItemDTO> items;
}
