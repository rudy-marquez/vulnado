package com.scalesec.vulnado;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assume.assumeTrue;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.Test;

/**
 * Verifies that Cowsay.run passes user input as a single argument to the
 * cowsay executable instead of interpreting it with a shell.
 */
public class CowsayTest {

  private static void assumeCowsayInstalled() {
    assumeTrue(new File("/usr/games/cowsay").canExecute());
  }

  @Test
  public void benignInputIsRendered() {
    assumeCowsayInstalled();
    String out = Cowsay.run("hello");
    assertTrue(out.contains("hello"));
  }

  @Test
  public void shellMetacharactersAreNotExecuted() throws Exception {
    assumeCowsayInstalled();
    Path marker = Files.createTempFile("cowsay-injection", ".tmp");
    Files.delete(marker);
    try {
      String payload = "x'; touch " + marker + "; echo '";
      String out = Cowsay.run(payload);
      assertFalse("injected command must not run", Files.exists(marker));
      assertTrue(out.contains("touch"));
    } finally {
      Files.deleteIfExists(marker);
    }
  }

  @Test
  public void commandSubstitutionIsNotExpanded() {
    assumeCowsayInstalled();
    String out = Cowsay.run("$(echo INJECTED)");
    assertTrue(out.contains("$(echo INJECTED)"));
    assertEquals(-1, out.indexOf("( INJECTED )"));
  }

  @Test
  public void leadingDashIsTreatedAsMessageNotOption() {
    assumeCowsayInstalled();
    String out = Cowsay.run("-f /etc/passwd");
    assertTrue(out.contains("-f /etc/passwd"));
  }
}
