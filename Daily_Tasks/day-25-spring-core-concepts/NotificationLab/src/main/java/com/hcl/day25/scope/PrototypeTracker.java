package com.hcl.day25.scope;

import jakarta.annotation.PostConstruct;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class PrototypeTracker {

    public PrototypeTracker() {
        System.out.println("PrototypeTracker constructor called.");
    }

    @PostConstruct
    public void initialize() {
        System.out.println("PrototypeTracker initialized.");
    }

    public void displayIdentity() {
        System.out.println(
            "Prototype object identity: "
            + System.identityHashCode(this)
        );
    }
}