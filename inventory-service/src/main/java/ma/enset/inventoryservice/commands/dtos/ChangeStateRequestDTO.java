package ma.enset.inventoryservice.commands.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.enset.inventoryservice.common.ProductState;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChangeStateRequestDTO {
    private ProductState state;
}
