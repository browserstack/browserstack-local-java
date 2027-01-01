package com.browserstack.local;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.junit.Assume.assumeFalse;

public class LocalStopTest {
    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    // The binary is only a local fixture; it never opens a tunnel or uses a real key.
    private Map<String, String> optionsWithLocalBinary() throws Exception {
        assumeFalse(System.getProperty("os.name").toLowerCase().contains("windows"));
        File binary = folder.newFile("BrowserStackLocal");
        Files.write(binary.toPath(),
                ("#!/bin/sh\nif [ \"$1\" = \"--version\" ]; then\n"
                        + "  echo 'BrowserStack Local version 1.0'\nfi\nexit 0\n")
                        .getBytes(StandardCharsets.UTF_8));
        assertTrue(binary.setExecutable(true));
        Map<String, String> options = new HashMap<String, String>();
        options.put("binarypath", binary.getAbsolutePath());
        return options;
    }

    private void assertMissingKey(Local local, Map<String, String> options) throws Exception {
        try {
            local.stop(options);
            fail("Expected a clear error for a missing access key");
        } catch (LocalException e) {
            assertTrue(e.getMessage().contains("access key"));
            assertNull(local.command);
        }
    }

    @Test
    public void testStopWithMissingKey() throws Exception {
        assertMissingKey(new Local(), optionsWithLocalBinary());
    }

    @Test
    public void testStopWithNullKey() throws Exception {
        Map<String, String> options = optionsWithLocalBinary();
        options.put("key", null);
        assertMissingKey(new Local(), options);
    }

    @Test
    public void testStopWithBlankKey() throws Exception {
        Map<String, String> options = optionsWithLocalBinary();
        options.put("key", "  ");
        assertMissingKey(new Local(), options);
    }

    @Test
    public void testStopWithNullOptions() throws Exception {
        assertMissingKey(new Local(), null);
    }

    @Test
    public void testStopWithMissingStoredKey() throws Exception {
        Local local = new Local();
        local.pid = 123;
        local.startOptions = new HashMap<String, String>();
        local.binaryPath = "unused";
        try {
            local.stop();
            fail("Expected a clear error for a missing stored access key");
        } catch (LocalException e) {
            assertTrue(e.getMessage().contains("access key"));
            assertNull(local.command);
            assertEquals(123, local.pid);
        }
    }

    @Test
    public void testStopWithValidKey() throws Exception {
        Local local = new Local();
        Map<String, String> options = optionsWithLocalBinary();
        options.put("key", "test-key");
        local.stop(options);
        assertTrue(local.command.contains("stop"));
        assertEquals("test-key", local.command.get(local.command.indexOf("--key") + 1));
        assertFalse(local.isRunning());
    }

    @Test
    public void testStopWithoutRunningTunnelIsNoOp() throws Exception {
        Local local = new Local();
        local.stop();
        assertNull(local.command);
        assertFalse(local.isRunning());
    }
}
