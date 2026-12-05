package com.scalesec.vulnado;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assume.assumeTrue;

import java.io.File;

import org.junit.Test;

/**
 * Verifies that CowController.cowsay HTML-encodes the process output so that
 * reflected input cannot be interpreted as markup by the browser.
 *
 * The payload makes the shell echo markup to stdout, which stands in for any
 * attacker-controlled text reaching the response body.
 */
public class CowControllerTest {

  private final CowController controller = new CowController();

  @Test
  public void cowsayEncodesScriptTagsInOutput() {
    assumeTrue(new File("/bin/bash").exists() || new File("/usr/bin/bash").exists());

    String payload = "'; echo '<script>alert(1)</script>'; echo '";

    String result = controller.cowsay(payload);

    assertFalse(result.contains("<script>"));
    assertFalse(result.contains("</script>"));
    assertTrue(result.contains("&lt;script&gt;alert(1)&lt;/script&gt;"));
  }

  @Test
  public void cowsayEncodesAttributeBreakoutCharacters() {
    assumeTrue(new File("/bin/bash").exists() || new File("/usr/bin/bash").exists());

    String payload = "'; echo '\"><img src=x onerror=alert(1)>'; echo '";

    String result = controller.cowsay(payload);

    assertFalse(result.contains("<img"));
    assertFalse(result.contains("\">"));
    assertTrue(result.contains("&quot;&gt;&lt;img src=x onerror=alert(1)&gt;"));
  }

  @Test
  public void cowsayDefaultInputIsNotRenderedAsMarkup() {
    String result = controller.cowsay("I love Linux!");

    assertFalse(result.contains("<"));
    assertFalse(result.contains(">"));
  }
}
