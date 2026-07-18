package com.brokerage.model;

import lombok.Data;
import lombok.Builder;

@Data
@Builder
public class User {
    private String userId;
    private String name;
    private String email;
}
