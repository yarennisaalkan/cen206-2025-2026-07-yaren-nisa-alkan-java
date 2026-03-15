/**

@file CtrackerTest.java
@brief This file contains the test cases for the Ctracker class.
@details This file includes test methods to validate the functionality of the Ctracker class. It uses JUnit 5 for unit testing.
*/
package com.yaren.ctracker;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * @class CtrackerTest
 * @brief This class represents the test class for the Ctracker class.
 * @details The CtrackerTest class provides test methods to verify the behavior
 *          of the Ctracker class and its utility methods.
 * @author yarennisaalkan
 */
public class CtrackerTest {

  /**
   * @brief This method is executed once before all test methods.
   * @throws Exception if setup fails.
   */
  @BeforeAll
  public static void setUpBeforeClass() throws Exception {
  }

  /**
   * @brief This method is executed once after all test methods.
   * @throws Exception if teardown fails.
   */
  @AfterAll
  public static void tearDownAfterClass() throws Exception {
  }

  /**
   * @brief This method is executed before each test method.
   * @throws Exception if setup fails.
   */
  @BeforeEach
  public void setUp() throws Exception {
  }

  /**
   * @brief This method is executed after each test method.
   * @throws Exception if teardown fails.
   */
  @AfterEach
  public void tearDown() throws Exception {
  }

  /**
   * @brief Tests the getAppName method.
   * @details Verifies that the getAppName method returns the correct
   *          application name string.
   */
  @Test
  public void testGetAppName() {
    Ctracker tracker = new Ctracker();
    assertEquals("Personal Career Tracker", tracker.getAppName());
  }
}
