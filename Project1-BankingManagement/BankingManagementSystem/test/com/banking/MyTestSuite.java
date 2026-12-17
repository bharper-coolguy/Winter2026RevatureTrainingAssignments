package com.banking;

import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;



// Add all test classes here

@Suite
@SuiteDisplayName("MyTestSuite")
@SelectPackages("com.banking")
public class MyTestSuite {

}
