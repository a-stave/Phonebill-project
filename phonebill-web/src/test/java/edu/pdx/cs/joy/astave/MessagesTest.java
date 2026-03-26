package edu.pdx.cs.joy.astave;

import org.junit.jupiter.api.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

public class MessagesTest {
    @Test
    void testMessagePleaseIgnore() {
        String parameter = "TestParameter";
        String response = Messages.missingRequiredParameter(parameter);
        assertThat(response, containsString("The required parameter \"TestParameter\" is missing"));
    }
}
