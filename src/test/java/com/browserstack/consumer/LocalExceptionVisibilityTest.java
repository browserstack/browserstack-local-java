package com.browserstack.consumer;

import com.browserstack.local.LocalException;
import org.junit.Test;

import static org.junit.Assert.assertTrue;

public class LocalExceptionVisibilityTest {
    @Test
    public void testLocalExceptionIsAccessibleOutsideLocalPackage() {
        assertTrue(Exception.class.isAssignableFrom(LocalException.class));
    }
}
