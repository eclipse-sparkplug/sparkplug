/**
 * Copyright (c) 2026 Cirrus Link Solutions and others
 * <p>
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v2.0
 * which is available at https://www.eclipse.org/legal/epl-2.0/
 * <p>
 * SPDX-License-Identifier: EPL-2.0
 * <p>
 * Contributors:
 * Cirrus Link Solutions - initial implementation
 */
package org.eclipse.sparkplug.tck.test;

import static org.eclipse.sparkplug.tck.test.common.Constants.FAIL;
import static org.eclipse.sparkplug.tck.test.common.Constants.NOT_EXECUTED;
import static org.eclipse.sparkplug.tck.test.common.Constants.PASS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.TreeMap;

import org.eclipse.sparkplug.tck.test.common.Requirements;
import org.eclipse.sparkplug.tck.test.common.SparkplugTopic;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Exercises {@link Monitor#checkTopic(SparkplugTopic)}, which scores about ten assertion ids for
 * every message the TCK sees and is therefore what decides whether a topic-structure rule passes or
 * fails in a run.
 * <p>
 * The Monitor is constructed with a null {@link Results}: checkTopic records into the Monitor's own
 * result map and never reaches the Results object, so no HiveMQ extension runtime is needed.
 */
public class MonitorTopicCheckTest {

	private static void assertFailed(final String topic, final String id) {
		final String result = resultFor(topic, id);
		assertTrue(result != null && result.startsWith(FAIL), "expected a FAIL for " + id + ", got " + result);
	}

	private static String resultFor(final String topic, final String id) {
		final Monitor monitor = new Monitor(null);
		monitor.clearResults();
		monitor.checkTopic(SparkplugTopic.parse(topic));
		final TreeMap<String, String> results = monitor.getResults();
		return results.get("Monitor:" + id);
	}

	@Test
	@DisplayName(Requirements.ID_TOPIC_STRUCTURE + ": a well formed prefixed Device topic passes")
	public void wellFormedPrefixedDeviceTopicPasses() {
		assertEquals(PASS, resultFor("plant7/spPv4.0/DDATA/edge_node26/plc4", Requirements.ID_TOPIC_STRUCTURE));
	}

	@Test
	@DisplayName(Requirements.ID_INTRO_TOPIC_PREFIX_CHARS + ": a topic_prefix level is checked level by level")
	public void topicPrefixLevelIsCheckedOnItsOwn() {
		// The prefix is several MQTT topic levels, so each is checked separately: the / between
		// them is a separator, not a character within a level.
		assertFailed("pl+nt7/spPv4.0/NDATA/edge_node26", Requirements.ID_INTRO_TOPIC_PREFIX_CHARS);
	}

	@Test
	@DisplayName(Requirements.ID_TOPIC_STRUCTURE_NAMESPACE_VALID_TOPIC_PREFIX
			+ ": the topic_prefix rule is not scored when no prefix is present")
	public void topicPrefixRuleIsNotScoredWithoutAPrefix() {
		// Scoring it would report a PASS for a rule against which nothing was checked.
		assertEquals(NOT_EXECUTED, resultFor("spPv4.0/NDATA/edge_node26",
				Requirements.ID_TOPIC_STRUCTURE_NAMESPACE_VALID_TOPIC_PREFIX));
		assertEquals(PASS, resultFor("plant7/spPv4.0/NDATA/edge_node26",
				Requirements.ID_TOPIC_STRUCTURE_NAMESPACE_VALID_TOPIC_PREFIX));
	}

	@Test
	@DisplayName(Requirements.ID_INTRO_DEVICE_TOKENS_CHARS + ": a device_token is checked level by level")
	public void deviceTokenLevelIsCheckedOnItsOwn() {
		assertFailed("spPv4.0/DDATA/edge_node26/pl#4", Requirements.ID_INTRO_DEVICE_TOKENS_CHARS);
	}

	@Test
	@DisplayName(Requirements.ID_TOPICS_DEVICE_TOKENS_N_VERBS + ": REBIRTH is not scored against the N verb rule")
	public void rebirthIsExemptFromTheNVerbRule() {
		// REBIRTH is Edge Node shaped but is not one of the eight N verbs the assertion
		// enumerates, so the rule does not apply to it and must not be recorded for it.
		assertEquals(NOT_EXECUTED,
				resultFor("spPv4.0/REBIRTH/edge_node26", Requirements.ID_TOPICS_DEVICE_TOKENS_N_VERBS));
	}

	@Test
	@DisplayName(Requirements.ID_TOPIC_STRUCTURE + ": a prefixed STATE topic fails the structure rule")
	public void prefixedStateTopicFailsTheStructureRule() {
		assertFailed("plant7/spPv4.0/STATE/host_application_1", Requirements.ID_TOPIC_STRUCTURE);
	}

	@Test
	@DisplayName(Requirements.ID_TOPIC_STRUCTURE_NAMESPACE_A
			+ ": a device_token that reads like a superseded namespace is not a namespace")
	public void supersededNamespaceInDeviceTokenIsNotANamespace() {
		// Only level 0 names the namespace. A device_token that happens to read spBv1.0 is a
		// legal token, and scoring it as a superseded namespace would drop a conforming message.
		final String result =
				resultFor("spPv4.0/DDATA/edge_node26/spBv1.0", Requirements.ID_TOPIC_STRUCTURE_NAMESPACE_A);
		assertTrue(result == null || !result.startsWith(FAIL), "expected no failure, got " + result);
	}
}
