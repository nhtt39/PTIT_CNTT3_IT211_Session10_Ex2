package btvn.it211_ss10_ex2.dto;

import lombok.Data;

@Data
public class OrderRequest {
    private Long userId;
    private Double totalAmount;
}

