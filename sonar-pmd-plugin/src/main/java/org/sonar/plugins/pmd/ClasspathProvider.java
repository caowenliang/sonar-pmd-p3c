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
import java.util.Collection;

/**
 * Provides the project classpath to PMD so that type-resolution based rules can work.
 *
 * Replaces the old dependency on SonarJava's {@code JavaResourceLocator} extension, whose
 * registration is not guaranteed for third-party plugins on modern SonarQube versions.
 */
public interface ClasspathProvider {

    Collection<File> classpath();
}
