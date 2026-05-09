package com.micromart.dto.response;

import com.micromart.entity.Transaction;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionResponse {

    private Long id;
    private Transaction.TransactionType type;
    private Double amount;
    private String description;
    private LocalDateTime createdAt;
}
