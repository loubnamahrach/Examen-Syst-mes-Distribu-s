package ma.enset.analyticsservice.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderAnalytics {
    private Instant timestamp;
    private long orderCount;
    private double totalAmount;
    private double averageAmount;
    private String windowDuration;
}
