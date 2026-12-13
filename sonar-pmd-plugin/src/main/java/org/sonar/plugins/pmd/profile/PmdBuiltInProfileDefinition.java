/*
 * SonarQube PMD Plugin (P3C)
 * Adapted for SonarQube 26.x.
 *
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU Lesser General Public
 * License as published by the Free Software Foundation; either
 * version 3 of the License, or (at your option) any later version.
 */
package org.sonar.plugins.pmd.profile;

import java.io.InputStream;
import java.util.Collections;
import java.util.List;

import org.jdom.Document;
import org.jdom.input.SAXBuilder;
import org.sonar.api.server.profile.BuiltInQualityProfilesDefinition;
import org.sonar.plugins.pmd.PmdConstants;

/**
 * Built-in quality profile for PMD / P3C.
 *
 * The old {@code ProfileImporter}/{@code ProfileExporter} extension points were removed from the
 * SonarQube plugin API. Built-in quality profiles are now the supported way to ship a default set
 * of activated rules. This definition activates every rule declared in the bundled rules XML files,
 * preserving the behaviour of the original plugin where users imported a PMD ruleset.
 */
public class PmdBuiltInProfileDefinition implements BuiltInQualityProfilesDefinition {

    @Override
    public void define(Context context) {
        NewBuiltInQualityProfile mainProfile = context.createBuiltInQualityProfile(
                PmdConstants.REPOSITORY_NAME, PmdConstants.LANGUAGE_KEY);
        // Must NOT be the default profile: SonarQube allows at most one built-in default per
        // language, and SonarJava already provides "Sonar way" for java. Declaring this as
        // default makes startup fail with "Several Quality profiles are flagged as default".
        // The PMD profile is still fully usable - select it explicitly in project settings.
        mainProfile.setDefault(false);
        for (String xml : PmdConstants.MAIN_XML_RESOURCES) {
            extractRuleKeys(xml).forEach(key -> mainProfile.activateRule(PmdConstants.REPOSITORY_KEY, key));
        }
        mainProfile.done();

        NewBuiltInQualityProfile testProfile = context.createBuiltInQualityProfile(
                PmdConstants.TEST_REPOSITORY_NAME, PmdConstants.LANGUAGE_KEY);
        testProfile.setDefault(false);
        for (String xml : PmdConstants.TEST_XML_RESOURCES) {
            extractRuleKeys(xml).forEach(key -> testProfile.activateRule(PmdConstants.TEST_REPOSITORY_KEY, key));
        }
        testProfile.done();
    }

    /**
     * Reads the {@code key} attribute of every {@code <rule>} element from a bundled rules XML file.
     * Uses JDOM, which is already a plugin dependency.
     */
    private static List<String> extractRuleKeys(String xmlResource) {
        try (InputStream in = PmdBuiltInProfileDefinition.class.getResourceAsStream(xmlResource)) {
            if (in == null) {
                return Collections.emptyList();
            }
            Document doc = new SAXBuilder().build(in);
            List<String> keys = new java.util.ArrayList<>();
            @SuppressWarnings("unchecked")
            List<org.jdom.Element> rules = doc.getRootElement().getChildren("rule");
            for (org.jdom.Element element : rules) {
                String key = element.getAttributeValue("key");
                if (key != null && !key.isEmpty()) {
                    keys.add(key);
                }
            }
            return keys;
        } catch (Exception e) {
            throw new IllegalStateException("Failed to read PMD rules from " + xmlResource, e);
        }
    }
}
