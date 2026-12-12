package com.placement;

/** Custom checked exception for business-rule failures. */
public class EligibilityException extends Exception {
    public EligibilityException(String msg) { super(msg); }
}
