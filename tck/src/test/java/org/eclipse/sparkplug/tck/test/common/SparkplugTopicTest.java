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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.eclipse.sparkplug.tck.test.common.SparkplugTopic.Scope;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Exercises the Sparkplug 4 topic grammar.
 * <p>
 * These assertions run rather than being folded at compile time, because they call the parser. They
 * are the only place the variable-length ends of the topic are checked: a topic_prefix of any number
 * of levels before the namespace, and device_tokens of any number of levels after the edge_node_id.
 * Sparkplug 3's fixed positions, which the TCK indexed directly, would pass none of them.
 */
public class SparkplugTopicTest {

	@Test
	@DisplayName(Requirements.ID_TOPIC_STRUCTURE + ": an unprefixed Edge Node topic parses into its elements")
	public void parsesUnprefixedNodeTopic() {
		final SparkplugTopic topic = SparkplugTopic.parse("spPv4.0/NBIRTH/edge_node26");

		assertTrue(topic.isSparkplug());
		assertEquals(0, topic.getNamespaceIndex());
		assertEquals("spPv4.0", topic.getNamespace());
		assertEquals("", topic.getTopicPrefix());
		assertEquals(List.of(), topic.getTopicPrefixLevels());
		assertEquals("NBIRTH", topic.getMessageType());
		assertEquals("edge_node26", topic.getEdgeNodeId());
		assertEquals(List.of(), topic.getDeviceTokens());
		assertNull(topic.getDeviceId());
		assertEquals(Scope.NODE, topic.getScope());
		assertTrue(topic.isWellFormed());
	}

	@Test
	@DisplayName(Requirements.ID_TOPIC_STRUCTURE_NAMESPACE_VALID_TOPIC_PREFIX
			+ ": a topic_prefix of several levels is recognised before the namespace")
	public void parsesMultiLevelTopicPrefix() {
		final SparkplugTopic topic = SparkplugTopic.parse("plant7/line3/spPv4.0/NDATA/edge_node26");

		assertTrue(topic.isSparkplug());
		assertEquals(2, topic.getNamespaceIndex());
		assertEquals("plant7/line3", topic.getTopicPrefix());
		assertEquals(List.of("plant7", "line3"), topic.getTopicPrefixLevels());
		assertEquals("NDATA", topic.getMessageType());
		assertEquals("edge_node26", topic.getEdgeNodeId());
		assertTrue(topic.isWellFormed());
	}

	@Test
	@DisplayName(Requirements.ID_TOPICS_DEVICE_TOKENS_VALID + ": device_tokens of several levels are recognised")
	public void parsesMultiLevelDeviceTokens() {
		final SparkplugTopic topic = SparkplugTopic.parse("spPv4.0/DBIRTH/edge_node26/plc4/line3/machine1");

		assertEquals("edge_node26", topic.getEdgeNodeId());
		assertEquals(List.of("plc4", "line3", "machine1"), topic.getDeviceTokens());
		assertEquals("plc4/line3/machine1", topic.getDeviceId());
		assertEquals(Scope.DEVICE, topic.getScope());
		assertTrue(topic.isWellFormed());
	}

	@Test
	@DisplayName("A topic_prefix and device_tokens are told apart on the same topic")
	public void parsesTopicPrefixAndDeviceTokensTogether() {
		final SparkplugTopic topic = SparkplugTopic.parse("a/b/spJv4.0/DDATA/edge_node26/plc4/line3");

		assertEquals("spJv4.0", topic.getNamespace());
		assertEquals(List.of("a", "b"), topic.getTopicPrefixLevels());
		assertEquals("edge_node26", topic.getEdgeNodeId());
		assertEquals(List.of("plc4", "line3"), topic.getDeviceTokens());
		assertEquals("a/b/edge_node26", topic.getEdgeNodeDescriptor());
		assertEquals("a/b/edge_node26/plc4/line3", topic.getDeviceDescriptor());

		// An Edge Node topic names no Device, so it has no Device descriptor.
		assertNull(SparkplugTopic.parse("a/b/spJv4.0/NDATA/edge_node26").getDeviceDescriptor());
	}

	@Test
	@DisplayName(Requirements.ID_TOPIC_STRUCTURE_NAMESPACE_A + ": both Sparkplug 4 namespaces are recognised")
	public void recognisesBothNamespaces() {
		assertTrue(SparkplugTopic.parse("spPv4.0/NDATA/e").isSparkplug());
		assertTrue(SparkplugTopic.parse("spJv4.0/NDATA/e").isSparkplug());
		assertTrue(SparkplugTopic.isNamespace("spPv4.0"));
		assertTrue(SparkplugTopic.isNamespace("spJv4.0"));
		assertFalse(SparkplugTopic.isNamespace("spBv1.0"));
	}

	@Test
	@DisplayName(Requirements.ID_TOPIC_STRUCTURE_NAMESPACE_A
			+ ": a superseded namespace is not parsed as a Sparkplug 4 topic")
	public void supersededNamespaceIsNotSparkplugFour() {
		final SparkplugTopic topic = SparkplugTopic.parse("spBv1.0/group/NBIRTH/edge_node26");

		assertFalse(topic.isSparkplug());
		assertEquals(-1, topic.getNamespaceIndex());
		assertNull(topic.getNamespace());
		assertNull(topic.getMessageType());
		assertNull(topic.getEdgeNodeId());
		assertFalse(topic.isWellFormed());
	}

	@Test
	@DisplayName("A non-Sparkplug topic parses without throwing and reports itself as such")
	public void nonSparkplugTopicIsNotSparkplug() {
		for (final String candidate : List.of("", "SPARKPLUG_TCK/LOG", "/", "a/b/c/d")) {
			final SparkplugTopic topic = SparkplugTopic.parse(candidate);
			assertFalse(topic.isSparkplug(), candidate);
			assertFalse(topic.isWellFormed(), candidate);
		}
		assertFalse(SparkplugTopic.parse(null).isSparkplug());
	}

	@Test
	@DisplayName(Requirements.ID_TOPICS_STATE_SINGLE_NAMESPACE + ": STATE names a Host Application, not an Edge Node")
	public void parsesStateTopic() {
		final SparkplugTopic topic = SparkplugTopic.parse("spPv4.0/STATE/host_application_1");

		assertTrue(topic.isState());
		assertEquals(Scope.HOST, topic.getScope());
		assertEquals("host_application_1", topic.getHostApplicationId());
		assertNull(topic.getEdgeNodeId());
		assertEquals(List.of(), topic.getDeviceTokens());
		assertTrue(topic.isWellFormed());
	}

	@Test
	@DisplayName(Requirements.ID_TOPICS_STATE_SINGLE_NAMESPACE + ": a prefixed STATE topic is not well formed")
	public void prefixedStateTopicIsNotWellFormed() {
		// STATE is never prefixed: it always remains at spPv4.0/STATE/sparkplug_host_id so that an
		// Edge Node and the Host Application it waits on cannot end up on different topics.
		final SparkplugTopic topic = SparkplugTopic.parse("plant7/spPv4.0/STATE/host_application_1");

		assertTrue(topic.isState());
		assertEquals("host_application_1", topic.getHostApplicationId());
		assertFalse(topic.isWellFormed());
	}

	@Test
	@DisplayName(Requirements.ID_TOPICS_DEVICE_TOKENS_D_VERBS + ": a Device verb without device_tokens is malformed")
	public void deviceVerbRequiresDeviceTokens() {
		for (final String verb : List.of("DMETA", "DMMETA", "DBIRTH", "DREBIRTH", "DDATA", "DDEATH", "DCMD", "DRESP")) {
			final SparkplugTopic withoutTokens = SparkplugTopic.parse("spPv4.0/" + verb + "/edge_node26");
			assertEquals(Scope.DEVICE, withoutTokens.getScope(), verb);
			assertFalse(withoutTokens.isWellFormed(), verb);

			assertTrue(SparkplugTopic.parse("spPv4.0/" + verb + "/edge_node26/plc4").isWellFormed(), verb);
		}
	}

	@Test
	@DisplayName(Requirements.ID_TOPICS_DEVICE_TOKENS_N_VERBS + ": an Edge Node verb with device_tokens is malformed")
	public void nodeVerbRejectsDeviceTokens() {
		for (final String verb : List.of("NMETA", "NMMETA", "NBIRTH", "NREBIRTH", "NDATA", "NDEATH", "NCMD", "NRESP")) {
			final SparkplugTopic withTokens = SparkplugTopic.parse("spPv4.0/" + verb + "/edge_node26/plc4");
			assertEquals(Scope.NODE, withTokens.getScope(), verb);
			assertFalse(withTokens.isWellFormed(), verb);

			assertTrue(SparkplugTopic.parse("spPv4.0/" + verb + "/edge_node26").isWellFormed(), verb);
		}
	}

	@Test
	@DisplayName("REBIRTH has the shape of an Edge Node message but is not one of the 'N' verbs")
	public void rebirthRequestIsNodeShapedButDistinct() {
		// '[topic_prefix/]spPv4.0/REBIRTH/edge_node_id' is a Host Application's request that an
		// Edge Node republish. It carries no device_tokens, but it is not enumerated by
		// tck-id-topics-device-tokens-n-verbs, so it is kept apart from the 'N' verbs.
		final SparkplugTopic topic = SparkplugTopic.parse("plantA/spPv4.0/REBIRTH/E1");

		assertEquals(Scope.REBIRTH, topic.getScope());
		assertEquals("plantA", topic.getTopicPrefix());
		assertEquals("E1", topic.getEdgeNodeId());
		assertTrue(topic.isWellFormed());

		assertFalse(SparkplugTopic.parse("spPv4.0/REBIRTH/E1/D1").isWellFormed());
	}

	@Test
	@DisplayName("An undefined message_type verb is reported rather than guessed at")
	public void undefinedMessageTypeIsUnknown() {
		final SparkplugTopic topic = SparkplugTopic.parse("spPv4.0/NOTAVERB/edge_node26");

		assertTrue(topic.isSparkplug());
		assertEquals(Scope.UNKNOWN, topic.getScope());
		assertFalse(topic.isWellFormed());
	}

	@Test
	@DisplayName("A topic that ends before an element it needs is malformed, not an exception")
	public void truncatedTopicIsMalformed() {
		final SparkplugTopic namespaceOnly = SparkplugTopic.parse("spPv4.0");
		assertTrue(namespaceOnly.isSparkplug());
		assertNull(namespaceOnly.getMessageType());
		assertFalse(namespaceOnly.isWellFormed());

		final SparkplugTopic verbOnly = SparkplugTopic.parse("spPv4.0/NBIRTH");
		assertNull(verbOnly.getEdgeNodeId());
		assertFalse(verbOnly.isWellFormed());

		// An empty trailing level is kept rather than trimmed, so the caller can see it.
		final SparkplugTopic trailingSlash = SparkplugTopic.parse("spPv4.0/NBIRTH/edge_node26/");
		assertEquals(List.of(""), trailingSlash.getDeviceTokens());
		assertFalse(trailingSlash.isWellFormed());
	}

	@Test
	@DisplayName(Requirements.ID_TOPIC_STRUCTURE_NAMESPACE_UNIQUE_EDGE_NODE_DESCRIPTOR
			+ ": the descriptor is the topic_prefix combined with the edge_node_id")
	public void edgeNodeDescriptorCombinesPrefixAndEdgeNodeId() {
		assertEquals("edge_node26", SparkplugTopic.parse("spPv4.0/NBIRTH/edge_node26").getEdgeNodeDescriptor());
		assertEquals("plant7/line3/edge_node26",
				SparkplugTopic.parse("plant7/line3/spPv4.0/NBIRTH/edge_node26").getEdgeNodeDescriptor());

		// Two Edge Nodes may share an edge_node_id as long as their topic_prefix differs, so the
		// descriptor and not the edge_node_id alone is what distinguishes them.
		assertFalse(SparkplugTopic.parse("plant7/spPv4.0/NBIRTH/edge_node26").getEdgeNodeDescriptor()
				.equals(SparkplugTopic.parse("plant8/spPv4.0/NBIRTH/edge_node26").getEdgeNodeDescriptor()));

		assertNull(SparkplugTopic.parse("spPv4.0/STATE/host_application_1").getEdgeNodeDescriptor());
	}

	@Test
	@DisplayName("The descriptor builder and the parsed descriptor agree")
	public void descriptorBuilderAgreesWithParsedDescriptor() {
		// Monitor stores its state under the descriptor derived from a parsed topic and looks it up
		// with the descriptor built from a topic_prefix and an edge_node_id. If the two derivations
		// ever disagreed every prefixed lookup would silently miss, so pin them together.
		assertEquals(SparkplugTopic.parse("plant7/line3/spPv4.0/NBIRTH/e1").getEdgeNodeDescriptor(),
				SparkplugTopic.edgeNodeDescriptor("plant7/line3", "e1"));
		assertEquals(SparkplugTopic.parse("spPv4.0/NBIRTH/e1").getEdgeNodeDescriptor(),
				SparkplugTopic.edgeNodeDescriptor("", "e1"));
		assertEquals("e1", SparkplugTopic.edgeNodeDescriptor(null, "e1"));
		assertEquals("plant7/e1", SparkplugTopic.edgeNodeDescriptor("plant7", "e1"));
	}

	@Test
	@DisplayName(Requirements.ID_TOPICS_STATE_SINGLE_NAMESPACE
			+ ": a STATE topic carries nothing after the sparkplug_host_id")
	public void stateTopicRejectsTrailingLevels() {
		final SparkplugTopic topic = SparkplugTopic.parse("spPv4.0/STATE/host_application_1/extra");

		assertTrue(topic.isState());
		assertEquals("host_application_1", topic.getHostApplicationId());
		assertFalse(topic.isWellFormed());
	}

	@Test
	@DisplayName("A topic with an empty identity element is malformed")
	public void emptyElementsAreMalformed() {
		// Monitor gates its whole handler dispatch on isWellFormed(), so an empty element must not
		// be admitted: it would key state on an identity that names nothing.
		assertFalse(SparkplugTopic.parse("spPv4.0/NBIRTH/").isWellFormed(), "empty edge_node_id");
		assertFalse(SparkplugTopic.parse("spPv4.0//e1").isWellFormed(), "empty message_type");
		assertFalse(SparkplugTopic.parse("spPv4.0/DDATA/e1//d2").isWellFormed(), "empty interior device_token");
		assertFalse(SparkplugTopic.parse("spPv4.0/DDATA/e1/d1/").isWellFormed(), "empty trailing device_token");
		assertFalse(SparkplugTopic.parse("spPv4.0/STATE/").isWellFormed(), "empty sparkplug_host_id");
	}

	@Test
	@DisplayName("Every topic level is exposed in order")
	public void levelsAreExposedInOrder() {
		// Monitor reads getLevels() to decide whether a topic is on a superseded namespace, which
		// is the only thing that records a failure for that assertion.
		assertEquals(List.of("spBv1.0", "group", "NBIRTH", "edge_node26"),
				SparkplugTopic.parse("spBv1.0/group/NBIRTH/edge_node26").getLevels());
		assertEquals(List.of("plant7", "spPv4.0", "DDATA", "e1", "d1"),
				SparkplugTopic.parse("plant7/spPv4.0/DDATA/e1/d1").getLevels());
	}

	@Test
	@DisplayName("Superseded namespaces are recognised as such")
	public void supersededNamespacesAreRecognised() {
		assertTrue(SparkplugTopic.isSupersededNamespace("spAv1.0"));
		assertTrue(SparkplugTopic.isSupersededNamespace("spBv1.0"));
		assertFalse(SparkplugTopic.isSupersededNamespace("spPv4.0"));
		assertFalse(SparkplugTopic.isSupersededNamespace("spJv4.0"));
		assertFalse(SparkplugTopic.isSupersededNamespace(null));
	}

	@Test
	@DisplayName("Two parses of the same topic are equal")
	public void valueEquality() {
		final SparkplugTopic one = SparkplugTopic.parse("plant7/spPv4.0/NDATA/e1");
		final SparkplugTopic same = SparkplugTopic.parse("plant7/spPv4.0/NDATA/e1");
		final SparkplugTopic other = SparkplugTopic.parse("plant8/spPv4.0/NDATA/e1");

		assertEquals(one, same);
		assertEquals(one.hashCode(), same.hashCode());
		assertNotEquals(one, other);
		assertNotEquals(one, null);
		assertNotEquals(one, "plant7/spPv4.0/NDATA/e1");
	}

	@Test
	@DisplayName("Building a topic and parsing it back yields the same elements")
	public void buildAndParseRoundTrip() {
		assertEquals("spPv4.0/NBIRTH/edge_node26",
				SparkplugTopic.nodeTopic(null, "spPv4.0", "NBIRTH", "edge_node26"));
		assertEquals("plant7/line3/spPv4.0/NBIRTH/edge_node26",
				SparkplugTopic.nodeTopic("plant7/line3", "spPv4.0", "NBIRTH", "edge_node26"));
		assertEquals("spPv4.0/DDATA/edge_node26/plc4/line3",
				SparkplugTopic.deviceTopic("", "spPv4.0", "DDATA", "edge_node26", "plc4/line3"));

		final SparkplugTopic parsed =
				SparkplugTopic.parse(SparkplugTopic.deviceTopic("plant7", "spJv4.0", "DBIRTH", "e1", "d1/d2"));
		assertEquals("plant7", parsed.getTopicPrefix());
		assertEquals("spJv4.0", parsed.getNamespace());
		assertEquals("DBIRTH", parsed.getMessageType());
		assertEquals("e1", parsed.getEdgeNodeId());
		assertEquals("d1/d2", parsed.getDeviceId());
		assertTrue(parsed.isWellFormed());
	}

	@Test
	@DisplayName("A topic_prefix level is never mistaken for the namespace element")
	public void firstNamespaceLevelWins() {
		// A topic_prefix level MUST NOT equal the namespace element string, which is what makes
		// scanning for the first namespace level unambiguous. A later level that happens to repeat
		// the namespace string is therefore a device_token, not a second namespace.
		final SparkplugTopic topic = SparkplugTopic.parse("spPv4.0/DDATA/edge_node26/spPv4.0");

		assertEquals(0, topic.getNamespaceIndex());
		assertEquals("DDATA", topic.getMessageType());
		assertEquals(List.of("spPv4.0"), topic.getDeviceTokens());
	}

	@Test
	@DisplayName(Requirements.ID_TOPICS_STATE_SINGLE_NAMESPACE
			+ ": a STATE topic on the JSON namespace is not well formed")
	public void jsonNamespaceStateTopicIsNotWellFormed() {
		// STATE is always published on spPv4.0 whatever the payload encoding, so spJv4.0 is wrong
		// for it even though spJv4.0 is a valid Sparkplug 4 namespace everywhere else.
		final SparkplugTopic topic = SparkplugTopic.parse("spJv4.0/STATE/host_application_1");

		assertTrue(topic.isState());
		assertEquals("host_application_1", topic.getHostApplicationId());
		assertFalse(topic.isWellFormed());
	}

	@Test
	@DisplayName(Requirements.ID_TOPIC_STRUCTURE + ": an empty topic_prefix level is not well formed")
	public void emptyTopicPrefixLevelIsNotWellFormed() {
		// A leading / is a legal MQTT topic and a distinct one, but its empty prefix level joins
		// back to the empty string, which would give it the same Edge Node descriptor as a topic
		// with no prefix at all. Monitor keys its state on that descriptor, so the two must not
		// collapse.
		final SparkplugTopic topic = SparkplugTopic.parse("/spPv4.0/NBIRTH/edge_node26");

		assertEquals("edge_node26", topic.getEdgeNodeId());
		assertFalse(topic.isWellFormed());
		assertTrue(SparkplugTopic.parse("spPv4.0/NBIRTH/edge_node26").isWellFormed());
	}

	@Test
	@DisplayName(Requirements.ID_TOPIC_STRUCTURE_NAMESPACE_VALID_TOPIC_PREFIX
			+ ": a topic_prefix level equal to the namespace leaves the topic malformed")
	public void topicPrefixEqualToNamespaceIsMalformed() {
		// The clause cannot be enforced directly, because locating the namespace is what decides
		// which levels are the prefix. It is enforced indirectly: the level after the first
		// namespace is then not a message_type verb, so the topic has no scope and is malformed.
		// That fallback is load-bearing, so it is asserted rather than left to inspection.
		for (final String topic : List.of("spPv4.0/spPv4.0/NDATA/edge_node26",
				"plant7/spPv4.0/spPv4.0/NDATA/edge_node26")) {
			final SparkplugTopic parsed = SparkplugTopic.parse(topic);

			assertEquals(Scope.UNKNOWN, parsed.getScope(), topic);
			assertFalse(parsed.isWellFormed(), topic);
		}
	}
}
