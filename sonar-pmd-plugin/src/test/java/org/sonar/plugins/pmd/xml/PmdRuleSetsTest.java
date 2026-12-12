/*
 * SonarQube PMD Plugin (P3C)
 * Adapted for SonarQube 26.x.
 */
package org.sonar.plugins.pmd.xml;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.sonar.api.batch.rule.ActiveRules;
import org.sonar.api.utils.ValidationMessages;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class PmdRuleSetsTest {

    private ValidationMessages messages;

    @BeforeEach
    void setup() {
        messages = ValidationMessages.create();
    }

    @Test
    void whenClosingTheResourceAfterParsingFailsThenReturnsResultQuietly() {
        // A real Reader that throws on close(), avoiding Mockito inline-mock issues on modern JDKs.
        final StringReader delegate = new StringReader("<rules/>");
        Reader failingReader = new Reader() {
            @Override
            public int read(char[] cbuf, int off, int len) throws IOException {
                return delegate.read(cbuf, off, len);
            }

            @Override
            public void close() throws IOException {
                throw new IOException("close failed");
            }
        };

        final PmdRuleSet result = PmdRuleSets.from(failingReader, messages);

        assertThat(result).isNotNull();
    }

    @Test
    void whenActiveRulesGivenThenRuleSetIsReturned() {
        final ActiveRules mockedRules = mock(ActiveRules.class);
        final String anyRepoKey = "TEST";

        final PmdRuleSet result = PmdRuleSets.from(mockedRules, anyRepoKey);

        assertThat(result).isNotNull();
    }
}
