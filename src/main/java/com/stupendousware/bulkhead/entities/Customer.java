package com.stupendousware.bulkhead.entities;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
public class Customer {
    private Profile profile;
    private Eligibility eligibility;
    private Financial financial;
}
