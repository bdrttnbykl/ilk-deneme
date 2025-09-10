package com.halisaha.factory;

import com.halisaha.model.BusinessOwner;
import com.halisaha.model.User;

public class BusinessOwnerFactory implements UserFactory {
    @Override
    public User createUser(String name, String email, String password) {
        return new BusinessOwner(name, email, password);
    }
}
