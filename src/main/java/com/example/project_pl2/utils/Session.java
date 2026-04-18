package com.example.project_pl2.utils;

import com.example.project_pl2.models.User;

public class Session {
    private static User currentUser;

    public static void setUser(User user) {
        currentUser = user;
    }

    public static User getUser() {
        return currentUser;
   }
   public static void clear(){
        currentUser=null;
   }
}