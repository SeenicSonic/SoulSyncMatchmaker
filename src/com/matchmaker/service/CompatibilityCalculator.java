// CompatibilityCalculator.java
package com.matchmaker.service;
import com.matchmaker.model.User;

public interface CompatibilityCalculator {
    int calculateMatchPercentage(User currentUser, User candidate);
}