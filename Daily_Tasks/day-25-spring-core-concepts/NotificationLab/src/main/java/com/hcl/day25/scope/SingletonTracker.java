package com.hcl.day25.scope;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

import org.springframework.stereotype.Component;

@Component
public class SingletonTracker {

    public SingletonTracker() {
        System.out.println("SingletonTracker constructor called.");
    }

    @PostConstruct
    public void initialize() {
        System.out.println("SingletonTracker initialized.");
    }

    public void displayIdentity() {
        System.out.println(
            "Singleton object identity: "
            + System.identityHashCode(this)
        );
    }

    @PreDestroy
    public void destroy() {
        System.out.println("SingletonTracker destroyed.");
    }
}