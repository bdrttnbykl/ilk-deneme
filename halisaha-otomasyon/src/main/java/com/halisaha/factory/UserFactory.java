package com.halisaha.factory;

import com.halisaha.model.User;

public interface UserFactory {
  public  User createUser(String name, String email, String password);
}
