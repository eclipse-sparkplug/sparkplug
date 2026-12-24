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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import com.hivemq.extension.sdk.api.annotations.NotNull;
import com.hivemq.extension.sdk.api.annotations.Nullable;

/**
 * A parsed Sparkplug 4 topic.
 * <p>
 * Sparkplug 4 defines the topic as
 *
 * <pre>
 *   [topic_prefix/]namespace/message_type/edge_node_id[/device_tokens]
 * </pre>
 *
 * Neither end of that is a fixed topic level. The topic_prefix is zero or more levels that precede
 * the namespace, and the device_tokens are one or more levels that follow the edge_node_id on
 * Device-scoped message types. Sparkplug 3's group_id element, which sat at a known level, has been
 * removed. Positional indexing of split topic levels, which the TCK relied on throughout, therefore
 * no longer identifies any element, and this class replaces it.
 * <p>
 * The namespace element is located by scanning the levels for the first one equal to a Sparkplug
 * namespace constant. That is unambiguous, and not a heuristic:
 * tck-id-topic-structure-namespace-valid-topic-prefix forbids a topic_prefix level from being equal
 * to the namespace element string, so no earlier level can be mistaken for it.
 * <p>
 * One consequence is that the same rule's "a topic_prefix level MUST NOT equal the namespace
 * element string" clause cannot be enforced from a parsed topic, because deciding which levels are
 * the topic_prefix is exactly what locating the namespace decides. For 'spPv4.0/spPv4.0/NDATA/e1'
 * the first level is taken as the namespace, so the second becomes the message_type and the topic
 * is reported malformed under tck-id-topic-structure instead. Counting namespace levels across the
 * whole topic would not help either: a device_token may legitimately be the text 'spPv4.0', since
 * tck-id-topics-device-tokens-valid allows any UTF-8 level without + or #.
 * <p>
 * STATE is the one topic that carries no topic_prefix and no edge_node_id; it is always
 * 'spPv4.0/STATE/sparkplug_host_id' (tck-id-topics-state-single-namespace), whatever payload
 * encoding the infrastructure uses.
 * <p>
 * Parsing is deliberately lenient: {@link #parse(String)} accepts any string and never throws, so
 * that a caller checking a topic against the specification can report precisely how a malformed
 * topic is malformed rather than losing it to an exception. Ask {@link #isSparkplug()} before
 * trusting any other accessor.
 */
public final class SparkplugTopic {

	/**
	 * The scope a message_type verb applies to, which fixes whether device_tokens are expected.
	 *
	 * @see Requirements#ID_TOPICS_DEVICE_TOKENS_D_VERBS
	 * @see Requirements#ID_TOPICS_DEVICE_TOKENS_N_VERBS
	 */
	public enum Scope {
		/** An Edge Node ('N') message type. Carries no device_tokens. */
		NODE,
		/** A Device ('D') message type. Carries one or more device_tokens. */
		DEVICE,
		/**
		 * REBIRTH, a Host Application's request that an Edge Node republish. Its topic is
		 * '[topic_prefix/]spPv4.0/REBIRTH/edge_node_id', so it has the shape of an Edge Node
		 * message, but it is not one of the 'N' verbs that
		 * tck-id-topics-device-tokens-n-verbs enumerates and is kept distinct for that reason.
		 */
		REBIRTH,
		/** STATE, published by a Host Application. Carries a sparkplug_host_id and nothing else. */
		HOST,
		/** A message_type verb the specification does not define. */
		UNKNOWN
	}

	private static final @NotNull List<String> NODE_MESSAGE_TYPES =
			List.of(Constants.TOPIC_PATH_NMETA, Constants.TOPIC_PATH_NMMETA, Constants.TOPIC_PATH_NBIRTH,
					Constants.TOPIC_PATH_NREBIRTH, Constants.TOPIC_PATH_NDATA, Constants.TOPIC_PATH_NDEATH,
					Constants.TOPIC_PATH_NCMD, Constants.TOPIC_PATH_NRESP);

	private static final @NotNull List<String> DEVICE_MESSAGE_TYPES =
			List.of(Constants.TOPIC_PATH_DMETA, Constants.TOPIC_PATH_DMMETA, Constants.TOPIC_PATH_DBIRTH,
					Constants.TOPIC_PATH_DREBIRTH, Constants.TOPIC_PATH_DDATA, Constants.TOPIC_PATH_DDEATH,
					Constants.TOPIC_PATH_DCMD, Constants.TOPIC_PATH_DRESP);

	private final @NotNull String topic;
	private final @NotNull List<String> levels;
	private final int namespaceIndex;
	private final @NotNull List<String> topicPrefixLevels;
	private final @Nullable String namespace;
	private final @Nullable String messageType;
	private final @Nullable String edgeNodeId;
	private final @Nullable String hostApplicationId;
	private final @NotNull List<String> deviceTokens;

	// Derived once here rather than on every accessor call. Monitor asks for the topic_prefix, the
	// device_tokens and the Edge Node descriptor on every message it handles, and the class is
	// immutable, so joining them repeatedly only costs allocations.
	private final @NotNull String topicPrefix;
	private final @Nullable String deviceId;
	private final @Nullable String edgeNodeDescriptor;
	private final @Nullable String deviceDescriptor;

	private SparkplugTopic(@NotNull String topic, @NotNull List<String> levels, int namespaceIndex,
			@NotNull List<String> topicPrefixLevels, @Nullable String namespace, @Nullable String messageType,
			@Nullable String edgeNodeId, @Nullable String hostApplicationId, @NotNull List<String> deviceTokens) {
		this.topic = topic;
		this.levels = levels;
		this.namespaceIndex = namespaceIndex;
		this.topicPrefixLevels = topicPrefixLevels;
		this.namespace = namespace;
		this.messageType = messageType;
		this.edgeNodeId = edgeNodeId;
		this.hostApplicationId = hostApplicationId;
		this.deviceTokens = deviceTokens;

		this.topicPrefix = String.join("/", topicPrefixLevels);
		this.deviceId = deviceTokens.isEmpty() ? null : String.join("/", deviceTokens);
		this.edgeNodeDescriptor = (edgeNodeId == null) ? null : edgeNodeDescriptor(this.topicPrefix, edgeNodeId);
		this.deviceDescriptor = (this.edgeNodeDescriptor == null || this.deviceId == null)
				? null
				: this.edgeNodeDescriptor + "/" + this.deviceId;
	}

	/**
	 * Parses an MQTT topic into its Sparkplug 4 elements.
	 * <p>
	 * Never throws and never returns null. A topic that carries no Sparkplug namespace level comes
	 * back with {@link #isSparkplug()} false and every element accessor empty, which is how a
	 * non-Sparkplug topic and a topic published on a superseded namespace both arrive.
	 *
	 * @param topic the MQTT topic of a received message, which may be any string
	 * @return the parsed topic, never null
	 */
	public static @NotNull SparkplugTopic parse(final @Nullable String topic) {
		final String rawTopic = (topic == null) ? "" : topic;

		// -1 keeps the trailing empty level of a topic such as "spPv4.0/NDATA/edge/", which is a
		// malformed topic that a caller has to be able to see rather than one silently trimmed.
		final List<String> levels = List.of(rawTopic.split("/", -1));

		int namespaceIndex = -1;
		for (int i = 0; i < levels.size(); i++) {
			if (isNamespace(levels.get(i))) {
				namespaceIndex = i;
				break;
			}
		}

		if (namespaceIndex < 0) {
			return new SparkplugTopic(rawTopic, levels, -1, List.of(), null, null, null, null, List.of());
		}

		// levels is already immutable (List.of over the split array) and is retained by this object,
		// so a subList view of it cannot leak or be mutated; copying it again buys nothing.
		final List<String> topicPrefixLevels = levels.subList(0, namespaceIndex);
		final String namespace = levels.get(namespaceIndex);
		final String messageType = levelAt(levels, namespaceIndex + 1);

		// STATE names a Host Application rather than an Edge Node, and the level after the verb is
		// the sparkplug_host_id. The remaining levels, if a malformed topic carries any, are left
		// in the level list for the caller to reject; they are not device_tokens.
		if (Constants.TOPIC_PATH_STATE.equals(messageType)) {
			return new SparkplugTopic(rawTopic, levels, namespaceIndex, topicPrefixLevels, namespace, messageType, null,
					levelAt(levels, namespaceIndex + 2), List.of());
		}

		final String edgeNodeId = levelAt(levels, namespaceIndex + 2);
		final List<String> deviceTokens = (levels.size() > namespaceIndex + 3)
				? levels.subList(namespaceIndex + 3, levels.size())
				: List.of();

		return new SparkplugTopic(rawTopic, levels, namespaceIndex, topicPrefixLevels, namespace, messageType,
				edgeNodeId, null, deviceTokens);
	}

	/**
	 * Builds the topic for an Edge Node ('N') message.
	 *
	 * @param topicPrefix the topic_prefix levels, which may be empty or null for an unprefixed topic
	 * @param namespace the namespace element, one of the two Sparkplug namespace constants
	 * @param messageType the message_type verb
	 * @param edgeNodeId the edge_node_id
	 * @return the assembled topic
	 */
	public static @NotNull String nodeTopic(final @Nullable String topicPrefix, final @NotNull String namespace,
			final @NotNull String messageType, final @NotNull String edgeNodeId) {
		return join(prefixLevels(topicPrefix), namespace, messageType, edgeNodeId);
	}

	/**
	 * Builds the topic for a Device ('D') message.
	 *
	 * @param topicPrefix the topic_prefix levels, which may be empty or null for an unprefixed topic
	 * @param namespace the namespace element, one of the two Sparkplug namespace constants
	 * @param messageType the message_type verb
	 * @param edgeNodeId the edge_node_id
	 * @param deviceTokens the device_tokens, as a / delimited string or a single level
	 * @return the assembled topic
	 */
	public static @NotNull String deviceTopic(final @Nullable String topicPrefix, final @NotNull String namespace,
			final @NotNull String messageType, final @NotNull String edgeNodeId, final @NotNull String deviceTokens) {
		return join(prefixLevels(topicPrefix), namespace, messageType, edgeNodeId, deviceTokens);
	}

	/**
	 * @param level a single MQTT topic level
	 * @return true when the level is one of the two Sparkplug 4 namespace constants
	 */
	public static boolean isNamespace(final @Nullable String level) {
		return Constants.TOPIC_ROOT_SP_PV_4_0.equals(level) || Constants.TOPIC_ROOT_SP_JV_4_0.equals(level);
	}

	/**
	 * Whether a level names a namespace that Sparkplug 4 supersedes.
	 * <p>
	 * 'spAv1.0' and 'spBv1.0' were the namespace constants of the deprecated Sparkplug A and of
	 * Sparkplug B. Neither is a valid Sparkplug 4 namespace
	 * (tck-id-topic-structure-namespace-a), so a topic published on one is reported as a
	 * violation rather than ignored.
	 *
	 * @param level a single MQTT topic level
	 * @return true when the level is a superseded Sparkplug namespace constant
	 */
	public static boolean isSupersededNamespace(final @Nullable String level) {
		return Constants.TOPIC_ROOT_SP_AV_1_0.equals(level) || Constants.TOPIC_ROOT_SP_BV_1_0.equals(level);
	}

	/**
	 * @return true when a Sparkplug namespace element was found, so the other accessors carry
	 *         meaning. False for a non-Sparkplug topic and for a superseded namespace such as
	 *         spBv1.0.
	 */
	public boolean isSparkplug() {
		return namespace != null;
	}

	/** @return the topic as received. */
	public @NotNull String getTopic() {
		return topic;
	}

	/** @return every MQTT topic level of the topic, in order. */
	public @NotNull List<String> getLevels() {
		return levels;
	}

	/** @return the level at which the namespace element was found, or -1 when there is none. */
	public int getNamespaceIndex() {
		return namespaceIndex;
	}

	/** @return the namespace element, or null when the topic carries none. */
	public @Nullable String getNamespace() {
		return namespace;
	}

	/** @return the topic_prefix levels, empty when the namespace is at the root of the topic. */
	public @NotNull List<String> getTopicPrefixLevels() {
		return topicPrefixLevels;
	}

	/**
	 * @return the topic_prefix as a / delimited string, or an empty string when there is none.
	 */
	public @NotNull String getTopicPrefix() {
		return topicPrefix;
	}

	/** @return the message_type verb, or null when the topic ends before it. */
	public @Nullable String getMessageType() {
		return messageType;
	}

	/** @return the edge_node_id, or null on STATE and on a topic that ends before it. */
	public @Nullable String getEdgeNodeId() {
		return edgeNodeId;
	}

	/** @return the sparkplug_host_id of a STATE topic, or null on any other topic. */
	public @Nullable String getHostApplicationId() {
		return hostApplicationId;
	}

	/** @return the device_tokens levels, empty when the topic carries none. */
	public @NotNull List<String> getDeviceTokens() {
		return deviceTokens;
	}

	/**
	 * @return the device_tokens as a / delimited string, or null when the topic carries none.
	 */
	public @Nullable String getDeviceId() {
		return deviceId;
	}

	/** @return the scope the message_type verb applies to. */
	public @NotNull Scope getScope() {
		if (messageType == null) {
			return Scope.UNKNOWN;
		}
		if (NODE_MESSAGE_TYPES.contains(messageType)) {
			return Scope.NODE;
		}
		if (DEVICE_MESSAGE_TYPES.contains(messageType)) {
			return Scope.DEVICE;
		}
		if (Constants.TOPIC_PATH_REBIRTH.equals(messageType)) {
			return Scope.REBIRTH;
		}
		if (Constants.TOPIC_PATH_STATE.equals(messageType)) {
			return Scope.HOST;
		}
		return Scope.UNKNOWN;
	}

	/** @return true when this is a STATE topic. */
	public boolean isState() {
		return Constants.TOPIC_PATH_STATE.equals(messageType);
	}

	/**
	 * The identity of the Edge Node this topic names.
	 * <p>
	 * tck-id-topic-structure-namespace-unique-edge-node-descriptor makes the topic_prefix combined
	 * with the edge_node_id unique across the infrastructure, so that pair, and not the
	 * edge_node_id alone, is what identifies an Edge Node. This is what the Sparkplug 3
	 * group_id/edge_node_id descriptor becomes.
	 *
	 * @return the descriptor, or null when the topic carries no edge_node_id
	 */
	public @Nullable String getEdgeNodeDescriptor() {
		return edgeNodeDescriptor;
	}

	/**
	 * Builds the identity of an Edge Node from its parts, the same way {@link
	 * #getEdgeNodeDescriptor()} derives it from a parsed topic.
	 *
	 * @param topicPrefix the topic_prefix, which may be empty or null
	 * @param edgeNodeId the edge_node_id
	 * @return the descriptor
	 */
	public static @NotNull String edgeNodeDescriptor(final @Nullable String topicPrefix,
			final @NotNull String edgeNodeId) {
		return (topicPrefix == null || topicPrefix.isEmpty()) ? edgeNodeId : topicPrefix + "/" + edgeNodeId;
	}

	/**
	 * The identity of the Device this topic names.
	 *
	 * @return the Edge Node descriptor followed by the device_tokens, or null when the topic names
	 *         no Device
	 */
	public @Nullable String getDeviceDescriptor() {
		return deviceDescriptor;
	}

	/**
	 * Whether the topic has the shape the message_type verb requires.
	 * <p>
	 * A Device verb requires at least one device_token
	 * (tck-id-topics-device-tokens-d-verbs); an Edge Node verb requires none
	 * (tck-id-topics-device-tokens-n-verbs); STATE is exactly namespace/STATE/sparkplug_host_id with
	 * no topic_prefix (tck-id-topics-state-single-namespace). Every element the verb requires must
	 * also be present and non-empty.
	 *
	 * @return true when the topic is well formed for its message_type
	 */
	public boolean isWellFormed() {
		if (!isSparkplug() || messageType == null || messageType.isEmpty()) {
			return false;
		}
		// An empty topic_prefix level is a distinct MQTT topic but collapses to the same
		// topic_prefix string, and so to the same Edge Node descriptor, as no prefix at all.
		if (!topicPrefixLevels.stream().allMatch(SparkplugTopic::isPresent)) {
			return false;
		}
		switch (getScope()) {
			case NODE :
			case REBIRTH :
				return isPresent(edgeNodeId) && deviceTokens.isEmpty();
			case DEVICE :
				return isPresent(edgeNodeId) && !deviceTokens.isEmpty() && deviceTokens.stream()
						.allMatch(SparkplugTopic::isPresent);
			case HOST :
				// STATE is always published on the spPv4.0 namespace whatever the payload
				// encoding, is never prefixed, and carries nothing after the sparkplug_host_id.
				return Constants.TOPIC_ROOT_SP_PV_4_0.equals(namespace) && topicPrefixLevels.isEmpty()
						&& isPresent(hostApplicationId) && levels.size() == namespaceIndex + 3;
			default :
				return false;
		}
	}

	@Override
	public @NotNull String toString() {
		return topic;
	}

	@Override
	public boolean equals(final Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof SparkplugTopic)) {
			return false;
		}
		return topic.equals(((SparkplugTopic) other).topic);
	}

	@Override
	public int hashCode() {
		return Objects.hash(topic);
	}

	private static @Nullable String levelAt(final @NotNull List<String> levels, final int index) {
		return (index >= 0 && index < levels.size()) ? levels.get(index) : null;
	}

	private static boolean isPresent(final @Nullable String element) {
		return element != null && !element.isEmpty();
	}

	private static @NotNull List<String> prefixLevels(final @Nullable String topicPrefix) {
		if (topicPrefix == null || topicPrefix.isEmpty()) {
			return Collections.emptyList();
		}
		return Arrays.asList(topicPrefix.split("/", -1));
	}

	private static @NotNull String join(final @NotNull List<String> topicPrefixLevels, final String... elements) {
		final List<String> all = new ArrayList<>(topicPrefixLevels);
		all.addAll(Arrays.asList(elements));
		return String.join("/", all);
	}
}
