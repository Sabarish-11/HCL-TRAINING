package com.hcl.day25.scope;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

@Component
public class ScopeDemo {

    private final ObjectProvider<SingletonTracker> singletonProvider;
    private final ObjectProvider<PrototypeTracker> prototypeProvider;

    // Constructor injection
    public ScopeDemo(
            ObjectProvider<SingletonTracker> singletonProvider,
            ObjectProvider<PrototypeTracker> prototypeProvider) {

        this.singletonProvider = singletonProvider;
        this.prototypeProvider = prototypeProvider;
    }

    public void demonstrateScopes() {

        System.out.println("\n========== SINGLETON SCOPE ==========");

        SingletonTracker singletonOne =
                singletonProvider.getObject();

        SingletonTracker singletonTwo =
                singletonProvider.getObject();

        singletonOne.displayIdentity();
        singletonTwo.displayIdentity();

        System.out.println(
                "Are both singleton objects the same? "
                + (singletonOne == singletonTwo)
        );

        System.out.println("\n========== PROTOTYPE SCOPE ==========");

        PrototypeTracker prototypeOne =
                prototypeProvider.getObject();

        PrototypeTracker prototypeTwo =
                prototypeProvider.getObject();

        prototypeOne.displayIdentity();
        prototypeTwo.displayIdentity();

        System.out.println(
                "Are both prototype objects the same? "
                + (prototypeOne == prototypeTwo)
        );
    }
}