package ma.enset.inventoryservice.commands.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.enset.inventoryservice.common.ProductState;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateProductRequestDTO {
    private String name;
    private double price;
    private int quantity;
    private ProductState state;
    private String categoryId;
}
