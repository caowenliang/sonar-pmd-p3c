/*
 * SonarQube PMD Plugin
 * Copyright (C) 2012-2019 SonarSource SA
 * mailto:info AT sonarsource DOT com
 *
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU Lesser General Public
 * License as published by the Free Software Foundation; either
 * version 3 of the License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 * Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with this program; if not, write to the Free Software Foundation,
 * Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301, USA.
 */
package org.sonar.plugins.pmd;

import net.sourceforge.pmd.lang.LanguageVersion;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * Tests the {@code sonar.java.source} -> PMD language version mapping.
 * Kept in a separate class from {@link PmdTemplateTest} because that legacy
 * class is excluded from compilation (it depends on SonarQube internal test
 * helpers removed in 9+/10+), whereas these tests only need the public PMD API.
 */
class PmdTemplateVersionTest {

    @Test
    void java20_is_the_highest_native_pmd_version() {
        LanguageVersion lv = PmdTemplate.languageVersion("20");
        assertThat(lv).isNotNull();
        assertThat(lv.getVersion()).isEqualTo("20");
    }

    @Test
    void java21_to_25_fall_back_to_pmd_max_version() {
        // PMD 6.55 has no grammar for Java 21+; these must map to its highest version (20)
        // instead of throwing "Unsupported Java version for PMD".
        String pmdMax = PmdTemplate.languageVersion("20").getVersion();
        for (String v : new String[]{"21", "22", "23", "24", "25"}) {
            assertThat(PmdTemplate.languageVersion(v).getVersion())
                    .as("Java %s should fall back to PMD max version", v)
                    .isEqualTo(pmdMax);
        }
    }

    @Test
    void legacy_version_schemes_still_resolve() {
        assertThat(PmdTemplate.languageVersion("1.8").getVersion()).isEqualTo("1.8");
        assertThat(PmdTemplate.languageVersion("11").getVersion()).isEqualTo("11");
        assertThat(PmdTemplate.languageVersion("1.11").getVersion()).isEqualTo("11");
    }

    @Test
    void unsupported_version_still_throws() {
        Throwable thrown = catchThrowable(() -> PmdTemplate.languageVersion("12.2"));
        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }
}
