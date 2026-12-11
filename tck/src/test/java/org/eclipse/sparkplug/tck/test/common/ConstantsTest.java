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
package org.eclipse.sparkplug.tck.test.common;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pins the constants the specification fixes by name to the values it requires.
 * <p>
 * Nothing else in the unit suite exercises a topic string, so without these assertions a mistyped
 * literal would compile and go unnoticed. The TCK's own tests build topics from these constants,
 * but they only run against an implementation under test.
 * <p>
 * Note what these assertions can and cannot do. A String or long initialised from a constant
 * expression is inlined at the use site, so the comparisons below are resolved when this class is
 * compiled rather than when it runs. Gradle recompiles dependents of a changed constant, so editing
 * a literal in {@link Constants} does fail these tests; comparing a packaged Constants against a
 * test compiled earlier does not. The derivation and rollover tests avoid that by reading the field
 * reflectively and by calling the code that uses it, so those two execute at runtime.
 */
public class ConstantsTest {

	@Test
	@DisplayName(Requirements.ID_TOPIC_STRUCTURE_NAMESPACE_A + ": the Protocol Buffers namespace is spPv4.0")
	public void protobufNamespaceMatchesSpecification() {
		assertEquals("spPv4.0", Constants.TOPIC_ROOT_SP_PV_4_0);
	}

	@Test
	@DisplayName(Requirements.ID_TOPIC_STRUCTURE_NAMESPACE_A + ": the JSON namespace is spJv4.0")
	public void jsonNamespaceMatchesSpecification() {
		assertEquals("spJv4.0", Constants.TOPIC_ROOT_SP_JV_4_0);
	}

	@Test
	@DisplayName(Requirements.ID_TOPICS_STATE_SINGLE_NAMESPACE + ": STATE stays on the spPv4.0 namespace")
	public void stateTopicStaysOnTheProtobufNamespace() throws Exception {
		// Read the field reflectively rather than naming the constant, which the compiler would
		// fold to its literal here. STATE is published on spPv4.0/STATE/sparkplug_host_id whatever
		// the payload encoding in use, so this derivation must not follow a per-run encoding
		// choice, and this is the assertion that would catch it if it ever did.
		assertEquals("spPv4.0/STATE", Constants.class.getField("TOPIC_ROOT_STATE").get(null));
	}

	@Test
	@DisplayName("Message type tokens match the verbs the topic namespace defines")
	public void messageTypeTokensMatchSpecification() {
		final Map<String, String> expected = Map.ofEntries(Map.entry("STATE", Constants.TOPIC_PATH_STATE),
				Map.entry("NBIRTH", Constants.TOPIC_PATH_NBIRTH), Map.entry("NDEATH", Constants.TOPIC_PATH_NDEATH),
				Map.entry("NCMD", Constants.TOPIC_PATH_NCMD), Map.entry("NDATA", Constants.TOPIC_PATH_NDATA),
				Map.entry("NRESP", Constants.TOPIC_PATH_NRESP), Map.entry("DBIRTH", Constants.TOPIC_PATH_DBIRTH),
				Map.entry("DDEATH", Constants.TOPIC_PATH_DDEATH), Map.entry("DCMD", Constants.TOPIC_PATH_DCMD),
				Map.entry("DDATA", Constants.TOPIC_PATH_DDATA), Map.entry("DRESP", Constants.TOPIC_PATH_DRESP));

		expected.forEach((token, constant) -> assertEquals(token, constant));
	}

	@Test
	@DisplayName("Sequence numbers roll over at MAX_SEQ rather than at the Sparkplug 3 bound of 255")
	public void sequenceNumbersRollOverAtMaxSeq() {
		// Exercised through Utils rather than asserted against the constant, so that this runs
		// rather than being folded away. Sparkplug 4 replaced the 0-255 range of Sparkplug 3.
		assertEquals(0, Utils.getNextSeq(Constants.MAX_SEQ));
		assertEquals(256, Utils.getNextSeq(255));
	}
}
