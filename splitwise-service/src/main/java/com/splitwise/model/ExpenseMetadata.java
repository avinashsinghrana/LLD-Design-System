package com.splitwise.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExpenseMetadata {
    private String name;
    private String imgUrl;
    private String notes;
}
