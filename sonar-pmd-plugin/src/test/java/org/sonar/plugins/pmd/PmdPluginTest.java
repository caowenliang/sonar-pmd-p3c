/*
 * SonarQube PMD Plugin (P3C)
 * Adapted for SonarQube 26.x.
 */
package org.sonar.plugins.pmd;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.sonar.api.Plugin;
import org.sonar.api.SonarEdition;
import org.sonar.api.SonarProduct;
import org.sonar.api.SonarQubeSide;
import org.sonar.api.SonarRuntime;
import org.sonar.api.utils.Version;
import org.sonar.plugins.pmd.profile.PmdBuiltInProfileDefinition;
import org.sonar.plugins.pmd.rule.PmdRulesDefinition;
import org.sonar.plugins.pmd.rule.PmdUnitTestsRulesDefinition;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PmdPluginTest {

    private final PmdPlugin subject = new PmdPlugin();

    @SuppressWarnings("unchecked")
    @Test
    void testPluginConfiguration() {
        SonarRuntime runtime = mock(SonarRuntime.class);
        when(runtime.getApiVersion()).thenReturn(Version.create(14, 5));
        when(runtime.getProduct()).thenReturn(SonarProduct.SONARQUBE);
        when(runtime.getSonarQubeSide()).thenReturn(SonarQubeSide.SCANNER);
        when(runtime.getEdition()).thenReturn(SonarEdition.COMMUNITY);
        Plugin.Context context = new Plugin.Context(runtime);

        subject.define(context);
        final List extensions = context.getExtensions();
        assertThat(extensions).hasSize(9);
        assertThat(extensions).contains(
                PmdSensor.class,
                PmdConfiguration.class,
                DefaultClasspathProvider.class,
                PmdExecutor.class,
                PmdRulesDefinition.class,
                PmdUnitTestsRulesDefinition.class,
                PmdBuiltInProfileDefinition.class,
                PmdViolationRecorder.class
        );
    }
}
