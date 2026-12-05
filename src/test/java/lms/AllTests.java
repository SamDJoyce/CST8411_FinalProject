package lms;

import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;

@Suite
@SelectPackages({
    "lms.model",
    "lms.repository",
    "lms.viewmodel",
    "lms.handler"
})
public class AllTests {

}