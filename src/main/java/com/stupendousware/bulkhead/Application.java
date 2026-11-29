package com.stupendousware.bulkhead;

import com.stupendousware.bulkhead.services.CustomerService;

public class Application {
    static void main(String[] args) {
        var customerService = new CustomerService();
        var customer = customerService.getCustomer();
        System.out.println("Customer has been received partially: " + customer);
        customerService.shutdown();
    }
}
