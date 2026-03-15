/**

@file CtrackerAppTest.java
@brief This file contains the test cases for the CtrackerApp class.
@details This file includes test methods to validate the functionality of the CtrackerApp class. It uses JUnit 5 for unit testing.
*/
package com.yaren.ctracker;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * @class CtrackerAppTest
 * @brief This class represents the test class for the CtrackerApp class.
 * @details The CtrackerAppTest class provides test methods to verify the
 *          behavior of the CtrackerApp class, including the main method.
 * @author yarennisaalkan
 */
public class CtrackerAppTest {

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
   * @brief Tests the main method of CtrackerApp.
   * @details Verifies that the main method runs without errors and produces
   *          the expected console output.
   */
  @Test
  public void testMainMethodOutput() {
    ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    PrintStream originalOut = System.out;
    System.setOut(new PrintStream(outContent));

    CtrackerApp.main(new String[] {});

    System.setOut(originalOut);
    assertTrue(outContent.toString().contains("Personal Career Tracker"));
  }
}
