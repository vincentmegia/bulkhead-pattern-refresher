package com.stupendousware.bulkhead.services;

import com.stupendousware.bulkhead.entities.Customer;
import com.stupendousware.bulkhead.entities.Eligibility;
import com.stupendousware.bulkhead.entities.Financial;
import com.stupendousware.bulkhead.entities.Profile;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeoutException;

public class CustomerService {
    private final ExecutorService profileExecutor = Executors.newFixedThreadPool(2);
    private final ExecutorService financialExecutor = Executors.newFixedThreadPool(2);
    private final ExecutorService eligibilityExecutor = Executors.newFixedThreadPool(2);

    public Customer getCustomer() {
        var profile = CompletableFuture.supplyAsync(Profile::new);

        var financial = CompletableFuture.supplyAsync(() -> {
            try {
                System.out.println("Simulating downstream call with going past SLA but success");
                Thread.sleep(3 * 1000);
                return new Financial();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });

        var eligibility = CompletableFuture.<Eligibility>supplyAsync(() -> {
            try {
                System.out.println("Simluating downstream call with timeout");
                Thread.sleep(6 * 1000);
                throw new TimeoutException();
            } catch (InterruptedException | TimeoutException e) {
                //handle here a new value or business agreed behavior
                //using completeTimeout or orTimeout is not recommened as thread still runs on background
                //which can create resource problems
                throw new RuntimeException(e);
            }
        });

        CompletableFuture.allOf(
                profile,
                financial,
                eligibility
        ).join();
        return new Customer(profile.join(), eligibility.join(), financial.join());
    }

    public void shutdown() {
        System.out.println("Shutting down profile executor");
        profileExecutor.shutdown();
        System.out.println("Shutting down financial executor");
        financialExecutor.shutdown();
        System.out.println("Shutting down eligibility executor");
        eligibilityExecutor.shutdown();
    }
}
