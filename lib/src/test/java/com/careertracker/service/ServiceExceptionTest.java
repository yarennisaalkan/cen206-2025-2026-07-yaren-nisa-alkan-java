package com.careertracker.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link ServiceException}.
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
class ServiceExceptionTest {

  /**
   * Tests the message-only constructor.
   */
  @Test
  void constructor_messageOnly_storesMessage() {
    ServiceException ex = new ServiceException("test error");
    assertEquals("test error", ex.getMessage());
  }

  /**
   * Tests the message-and-cause constructor.
   */
  @Test
  void constructor_messageAndCause_storesBoth() {
    RuntimeException cause = new RuntimeException("root cause");
    ServiceException ex = new ServiceException("wrapped error", cause);
    assertEquals("wrapped error", ex.getMessage());
    assertNotNull(ex.getCause());
    assertEquals("root cause", ex.getCause().getMessage());
  }
}
