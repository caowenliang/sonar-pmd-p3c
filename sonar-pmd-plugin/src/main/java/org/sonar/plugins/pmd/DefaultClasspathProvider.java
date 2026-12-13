/*
 * SonarQube PMD Plugin (P3C)
 * Adapted for SonarQube 26.x.
 *
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU Lesser General Public
 * License as published by the Free Software Foundation; either
 * version 3 of the License, or (at your option) any later version.
 */
package org.sonar.plugins.pmd;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.sonar.api.batch.ScannerSide;
import org.sonar.api.config.Configuration;
import org.sonar.api.utils.log.Logger;
import org.sonar.api.utils.log.Loggers;

/**
 * Default implementation of {@link ClasspathProvider}.
 *
 * Builds the classpath from the standard SonarJava analysis properties
 * ({@code sonar.java.binaries} and {@code sonar.java.libraries}). Using only the public
 * {@link Configuration} API avoids a hard dependency on SonarJava's internal classpath classes,
 * whose package changed across SonarJava versions and could break plugin loading on 26.x.
 */
@ScannerSide
public class DefaultClasspathProvider implements ClasspathProvider {

    private static final Logger LOG = Loggers.get(DefaultClasspathProvider.class);

    private static final List<String> CLASSPATH_PROPERTIES = Arrays.asList(
            "sonar.java.binaries",
            "sonar.java.libraries",
            "sonar.java.test.binaries",
            "sonar.java.test.libraries");

    private final Configuration configuration;

    public DefaultClasspathProvider(Configuration configuration) {
        this.configuration = configuration;
    }

    @Override
    public Collection<File> classpath() {
        Set<File> result = new LinkedHashSet<>();
        for (String property : CLASSPATH_PROPERTIES) {
            configuration.get(property).ifPresent(value -> addPaths(result, value));
        }
        return new ArrayList<>(result);
    }

    private static void addPaths(Set<File> result, String value) {
        for (String entry : value.split(",")) {
            String path = entry.trim();
            if (!path.isEmpty()) {
                result.add(new File(path));
            }
        }
        if (result.isEmpty() && !value.trim().isEmpty()) {
            LOG.debug("No readable classpath entries found in: " + value);
        }
    }
}
