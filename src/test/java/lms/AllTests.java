package lms;

import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;

@Suite
@SelectPackages({
	"lms.authorization",
	"lms.checkout",
	"lms.controller",
	"lms.handler",
	"lms.importer",
	"lms.model",
    "lms.repository",
    "lms.search",
    "lms.viewmodel"
})
public class AllTests {

}