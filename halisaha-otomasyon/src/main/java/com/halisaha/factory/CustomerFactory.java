package com.halisaha.factory;

import com.halisaha.model.Customer;
import com.halisaha.model.User;

public class CustomerFactory implements UserFactory {

    @Override
    public User createUser(String name, String email, String password) {
        return new Customer(name, email, password);
    }
}
