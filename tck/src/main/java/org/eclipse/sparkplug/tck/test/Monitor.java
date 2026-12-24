/*******************************************************************************
 * Copyright (c) 2021, 2023 Ian Craggs
 *
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v2.0
 * which is available at https://www.eclipse.org/legal/epl-2.0/
 * 
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *    Ian Craggs - initial implementation and documentation
 *******************************************************************************/

package org.eclipse.sparkplug.tck.test;

import static org.eclipse.sparkplug.tck.test.common.Constants.FAIL;
import static org.eclipse.sparkplug.tck.test.common.Constants.NOT_EXECUTED;
import static org.eclipse.sparkplug.tck.test.common.Constants.TOPIC_PATH_DBIRTH;
import static org.eclipse.sparkplug.tck.test.common.Constants.TOPIC_PATH_DDATA;
import static org.eclipse.sparkplug.tck.test.common.Constants.TOPIC_PATH_DDEATH;
import static org.eclipse.sparkplug.tck.test.common.Constants.TOPIC_PATH_NBIRTH;
import static org.eclipse.sparkplug.tck.test.common.Constants.TOPIC_PATH_NDATA;
import static org.eclipse.sparkplug.tck.test.common.Constants.TOPIC_PATH_NDEATH;
import static org.eclipse.sparkplug.tck.test.common.Constants.TOPIC_PATH_STATE;
import static org.eclipse.sparkplug.tck.test.common.Constants.TOPIC_ROOT_SP_JV_4_0;
import static org.eclipse.sparkplug.tck.test.common.Requirements.CASE_SENSITIVITY_SPARKPLUG_IDS;
import static org.eclipse.sparkplug.tck.test.common.Requirements.HOST_TOPIC_PHID_BIRTH_PAYLOAD;
import static org.eclipse.sparkplug.tck.test.common.Requirements.HOST_TOPIC_PHID_DEATH_PAYLOAD_TIMESTAMP_CONNECT;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_CASE_SENSITIVITY_SPARKPLUG_IDS;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_HOST_TOPIC_PHID_BIRTH_PAYLOAD;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_HOST_TOPIC_PHID_DEATH_PAYLOAD_TIMESTAMP_CONNECT;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_HOST_TOPIC_PHID_DEATH_PAYLOAD_TIMESTAMP_DISCONNECT_CLEAN;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_INTRO_DEVICE_TOKENS_CHARS;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_INTRO_DEVICE_TOKENS_STRING;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_INTRO_EDGE_NODE_ID_CHARS;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_INTRO_EDGE_NODE_ID_STRING;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_INTRO_EDGE_NODE_ID_UNIQUENESS;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_INTRO_TOPIC_PREFIX_CHARS;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_INTRO_TOPIC_PREFIX_STRING;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_MESSAGE_FLOW_DEVICE_BIRTH_PUBLISH_DBIRTH_PAYLOAD_SEQ;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_WILL_MESSAGE_PAYLOAD_BDSEQ;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_OPERATIONAL_BEHAVIOR_DATA_PUBLISH_DBIRTH;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_OPERATIONAL_BEHAVIOR_DATA_PUBLISH_DBIRTH_CHANGE;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_OPERATIONAL_BEHAVIOR_DATA_PUBLISH_DBIRTH_ORDER;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_OPERATIONAL_BEHAVIOR_DATA_PUBLISH_NBIRTH;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_OPERATIONAL_BEHAVIOR_DATA_PUBLISH_NBIRTH_CHANGE;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_OPERATIONAL_BEHAVIOR_DATA_PUBLISH_NBIRTH_ORDER;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_OPERATIONAL_BEHAVIOR_HOST_APPLICATION_CONNECT_WILL_PAYLOAD;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_OPERATIONAL_BEHAVIOR_HOST_APPLICATION_HOST_ID;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_PAYLOADS_DBIRTH_SEQ_INC;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_PAYLOADS_DDATA_SEQ_INC;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_PAYLOADS_DDEATH_SEQ_INC;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_PAYLOADS_NBIRTH_EDGE_NODE_DESCRIPTOR;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_PAYLOADS_NBIRTH_SEQ;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_PAYLOADS_NDATA_SEQ_INC;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_PAYLOADS_SEQUENCE_NUM_INCREMENTING;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_PAYLOADS_STATE_BIRTH_PAYLOAD;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_PAYLOADS_STATE_WILL_MESSAGE_PAYLOAD;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_PAYLOADS_TIMESTAMP_IN_UTC;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_PRINCIPLES_RBE_RECOMMENDED;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_TOPICS_DBIRTH_METRIC_REQS;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_TOPICS_NBIRTH_BDSEQ_INCREMENT;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_TOPICS_NBIRTH_METRIC_REQS;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_TOPICS_NMETA_TEMPLATES;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_TOPIC_STRUCTURE;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_TOPIC_STRUCTURE_NAMESPACE_A;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_TOPICS_DEVICE_TOKENS_D_VERBS;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_TOPICS_DEVICE_TOKENS_N_VERBS;
// TODO(#598): device_id UNIQUE / DUPLICATE-ACROSS-EDGE-NODE statements removed with the device_id
// element; re-implement as device_tokens coverage when the TCK topic model is updated.
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_TOPIC_STRUCTURE_NAMESPACE_UNIQUE_EDGE_NODE_DESCRIPTOR;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_TOPICS_DEVICE_TOKENS_VALID;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_TOPIC_STRUCTURE_NAMESPACE_VALID_EDGE_NODE_ID;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_TOPIC_STRUCTURE_NAMESPACE_VALID_TOPIC_PREFIX;
import static org.eclipse.sparkplug.tck.test.common.Requirements.INTRO_DEVICE_TOKENS_CHARS;
import static org.eclipse.sparkplug.tck.test.common.Requirements.INTRO_DEVICE_TOKENS_STRING;
import static org.eclipse.sparkplug.tck.test.common.Requirements.INTRO_EDGE_NODE_ID_CHARS;
import static org.eclipse.sparkplug.tck.test.common.Requirements.INTRO_EDGE_NODE_ID_STRING;
import static org.eclipse.sparkplug.tck.test.common.Requirements.INTRO_EDGE_NODE_ID_UNIQUENESS;
import static org.eclipse.sparkplug.tck.test.common.Requirements.INTRO_TOPIC_PREFIX_CHARS;
import static org.eclipse.sparkplug.tck.test.common.Requirements.INTRO_TOPIC_PREFIX_STRING;
import static org.eclipse.sparkplug.tck.test.common.Requirements.MESSAGE_FLOW_DEVICE_BIRTH_PUBLISH_DBIRTH_PAYLOAD_SEQ;
import static org.eclipse.sparkplug.tck.test.common.Requirements.MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_WILL_MESSAGE_PAYLOAD_BDSEQ;
import static org.eclipse.sparkplug.tck.test.common.Requirements.OPERATIONAL_BEHAVIOR_DATA_PUBLISH_DBIRTH;
import static org.eclipse.sparkplug.tck.test.common.Requirements.OPERATIONAL_BEHAVIOR_DATA_PUBLISH_DBIRTH_CHANGE;
import static org.eclipse.sparkplug.tck.test.common.Requirements.OPERATIONAL_BEHAVIOR_DATA_PUBLISH_DBIRTH_ORDER;
import static org.eclipse.sparkplug.tck.test.common.Requirements.OPERATIONAL_BEHAVIOR_DATA_PUBLISH_NBIRTH;
import static org.eclipse.sparkplug.tck.test.common.Requirements.OPERATIONAL_BEHAVIOR_DATA_PUBLISH_NBIRTH_CHANGE;
import static org.eclipse.sparkplug.tck.test.common.Requirements.OPERATIONAL_BEHAVIOR_DATA_PUBLISH_NBIRTH_ORDER;
import static org.eclipse.sparkplug.tck.test.common.Requirements.OPERATIONAL_BEHAVIOR_HOST_APPLICATION_CONNECT_WILL_PAYLOAD;
import static org.eclipse.sparkplug.tck.test.common.Requirements.OPERATIONAL_BEHAVIOR_HOST_APPLICATION_HOST_ID;
import static org.eclipse.sparkplug.tck.test.common.Requirements.PAYLOADS_DBIRTH_SEQ_INC;
import static org.eclipse.sparkplug.tck.test.common.Requirements.PAYLOADS_DDATA_SEQ_INC;
import static org.eclipse.sparkplug.tck.test.common.Requirements.PAYLOADS_DDEATH_SEQ_INC;
import static org.eclipse.sparkplug.tck.test.common.Requirements.PAYLOADS_NBIRTH_EDGE_NODE_DESCRIPTOR;
import static org.eclipse.sparkplug.tck.test.common.Requirements.PAYLOADS_NBIRTH_SEQ;
import static org.eclipse.sparkplug.tck.test.common.Requirements.PAYLOADS_NDATA_SEQ_INC;
import static org.eclipse.sparkplug.tck.test.common.Requirements.PAYLOADS_SEQUENCE_NUM_INCREMENTING;
import static org.eclipse.sparkplug.tck.test.common.Requirements.PAYLOADS_STATE_BIRTH_PAYLOAD;
import static org.eclipse.sparkplug.tck.test.common.Requirements.PAYLOADS_STATE_WILL_MESSAGE_PAYLOAD;
import static org.eclipse.sparkplug.tck.test.common.Requirements.PAYLOADS_TIMESTAMP_IN_UTC;
import static org.eclipse.sparkplug.tck.test.common.Requirements.PRINCIPLES_RBE_RECOMMENDED;
import static org.eclipse.sparkplug.tck.test.common.Requirements.TOPICS_DBIRTH_METRIC_REQS;
import static org.eclipse.sparkplug.tck.test.common.Requirements.TOPICS_NBIRTH_BDSEQ_INCREMENT;
import static org.eclipse.sparkplug.tck.test.common.Requirements.TOPICS_NBIRTH_METRIC_REQS;
import static org.eclipse.sparkplug.tck.test.common.Requirements.TOPICS_NMETA_TEMPLATES;
import static org.eclipse.sparkplug.tck.test.common.Requirements.TOPIC_STRUCTURE;
import static org.eclipse.sparkplug.tck.test.common.Requirements.TOPIC_STRUCTURE_NAMESPACE_A;
import static org.eclipse.sparkplug.tck.test.common.Requirements.TOPICS_DEVICE_TOKENS_D_VERBS;
import static org.eclipse.sparkplug.tck.test.common.Requirements.TOPICS_DEVICE_TOKENS_N_VERBS;
// TODO(#598): device_id UNIQUE / DUPLICATE-ACROSS-EDGE-NODE statements removed (see above).
import static org.eclipse.sparkplug.tck.test.common.Requirements.TOPIC_STRUCTURE_NAMESPACE_UNIQUE_EDGE_NODE_DESCRIPTOR;
import static org.eclipse.sparkplug.tck.test.common.Requirements.TOPICS_DEVICE_TOKENS_VALID;
import static org.eclipse.sparkplug.tck.test.common.Requirements.TOPIC_STRUCTURE_NAMESPACE_VALID_EDGE_NODE_ID;
import static org.eclipse.sparkplug.tck.test.common.Requirements.TOPIC_STRUCTURE_NAMESPACE_VALID_TOPIC_PREFIX;
import static org.eclipse.sparkplug.tck.test.common.Utils.checkUTC;
import static org.eclipse.sparkplug.tck.test.common.Utils.getNextSeq;
import static org.eclipse.sparkplug.tck.test.common.Utils.getSparkplugPayload;
import static org.eclipse.sparkplug.tck.test.common.Utils.setResult;
import static org.eclipse.sparkplug.tck.test.common.Utils.setResultIfNotFail;
import static org.eclipse.sparkplug.tck.test.common.Utils.setShouldResultIfNotFail;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

import org.eclipse.sparkplug.tck.sparkplug.Sections;
import org.eclipse.sparkplug.tck.test.common.SparkplugTopic;
import org.eclipse.tahu.protobuf.SparkplugBProto.DataType;
import org.eclipse.tahu.protobuf.SparkplugBProto.Payload.Metric;
import org.eclipse.tahu.protobuf.SparkplugBProto.Payload.Template;
import org.eclipse.tahu.protobuf.SparkplugBProto.PayloadOrBuilder;
import org.eclipse.sparkplug.tck.test.common.Utils;
import org.jboss.test.audit.annotations.SpecAssertion;
import org.jboss.test.audit.annotations.SpecVersion;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hivemq.extension.sdk.api.annotations.NotNull;
import com.hivemq.extension.sdk.api.events.client.ClientLifecycleEventListener;
import com.hivemq.extension.sdk.api.events.client.parameters.AuthenticationSuccessfulInput;
import com.hivemq.extension.sdk.api.events.client.parameters.ConnectionStartInput;
import com.hivemq.extension.sdk.api.events.client.parameters.DisconnectEventInput;
import com.hivemq.extension.sdk.api.packets.connect.ConnectPacket;
import com.hivemq.extension.sdk.api.packets.connect.WillPublishPacket;
import com.hivemq.extension.sdk.api.packets.disconnect.DisconnectPacket;
import com.hivemq.extension.sdk.api.packets.publish.PublishPacket;
import com.hivemq.extension.sdk.api.packets.subscribe.SubscribePacket;

/*
 * This Monitor class holds tests for assertions that don't neatly fit into a single test scenario,
 * or apply all the time, so it runs alongside all tests in the Host and Edge profiles. It does not
 * apply to the Broker profile, and is switched off in that case.
 */

@SpecVersion(
		spec = "sparkplug",
		version = "4.0.0-SNAPSHOT")
public class Monitor extends TCKTest implements ClientLifecycleEventListener {

	private static Logger logger = LoggerFactory.getLogger("Sparkplug");
	protected static final String TEST_FAILED_FOR_ASSERTION = "Monitor: Test failed for assertion ";
	private final TreeMap<String, String> testResults = new TreeMap<>();
	public static final @NotNull List<String> testIds = List.of(ID_INTRO_EDGE_NODE_ID_UNIQUENESS,
			// TODO(#598): removed device_id UNIQUE / DUPLICATE-ACROSS-EDGE-NODE assertion ids
			ID_TOPIC_STRUCTURE_NAMESPACE_UNIQUE_EDGE_NODE_DESCRIPTOR,
			ID_PAYLOADS_DBIRTH_SEQ_INC, ID_PAYLOADS_NBIRTH_EDGE_NODE_DESCRIPTOR, ID_TOPICS_DBIRTH_METRIC_REQS,
			ID_TOPICS_NBIRTH_METRIC_REQS, ID_TOPICS_NMETA_TEMPLATES, ID_TOPICS_NBIRTH_BDSEQ_INCREMENT,
			ID_PAYLOADS_STATE_WILL_MESSAGE_PAYLOAD, ID_HOST_TOPIC_PHID_DEATH_PAYLOAD_TIMESTAMP_CONNECT,
			ID_OPERATIONAL_BEHAVIOR_HOST_APPLICATION_CONNECT_WILL_PAYLOAD, ID_OPERATIONAL_BEHAVIOR_DATA_PUBLISH_NBIRTH,
			ID_OPERATIONAL_BEHAVIOR_DATA_PUBLISH_DBIRTH, ID_OPERATIONAL_BEHAVIOR_DATA_PUBLISH_NBIRTH_ORDER,
			ID_OPERATIONAL_BEHAVIOR_DATA_PUBLISH_DBIRTH_ORDER, ID_OPERATIONAL_BEHAVIOR_DATA_PUBLISH_NBIRTH_CHANGE,
			ID_OPERATIONAL_BEHAVIOR_DATA_PUBLISH_DBIRTH_CHANGE, ID_PRINCIPLES_RBE_RECOMMENDED,
			ID_PAYLOADS_STATE_BIRTH_PAYLOAD, ID_OPERATIONAL_BEHAVIOR_HOST_APPLICATION_HOST_ID,
			ID_CASE_SENSITIVITY_SPARKPLUG_IDS, ID_PAYLOADS_SEQUENCE_NUM_INCREMENTING, ID_PAYLOADS_TIMESTAMP_IN_UTC,
			ID_INTRO_TOPIC_PREFIX_STRING, ID_INTRO_TOPIC_PREFIX_CHARS, ID_INTRO_EDGE_NODE_ID_STRING,
			ID_INTRO_EDGE_NODE_ID_CHARS, ID_INTRO_DEVICE_TOKENS_STRING, ID_INTRO_DEVICE_TOKENS_CHARS, ID_TOPIC_STRUCTURE,
			ID_TOPICS_DEVICE_TOKENS_D_VERBS,
			ID_TOPICS_DEVICE_TOKENS_N_VERBS,
			ID_TOPIC_STRUCTURE_NAMESPACE_VALID_TOPIC_PREFIX, ID_TOPIC_STRUCTURE_NAMESPACE_VALID_EDGE_NODE_ID,
			ID_TOPICS_DEVICE_TOKENS_VALID,
			ID_MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_WILL_MESSAGE_PAYLOAD_BDSEQ, ID_HOST_TOPIC_PHID_BIRTH_PAYLOAD,
			ID_PAYLOADS_NDATA_SEQ_INC, ID_PAYLOADS_DDATA_SEQ_INC, ID_TOPIC_STRUCTURE_NAMESPACE_A,
			ID_PAYLOADS_DDEATH_SEQ_INC, ID_PAYLOADS_NBIRTH_SEQ,
			ID_MESSAGE_FLOW_DEVICE_BIRTH_PUBLISH_DBIRTH_PAYLOAD_SEQ);

	// Every map below is keyed on the Edge Node descriptor, the topic_prefix combined with the
	// edge_node_id, which is what tck-id-topic-structure-namespace-unique-edge-node-descriptor
	// makes unique across the infrastructure. In Sparkplug 3 this was the group_id and the
	// edge_node_id; the group_id element is gone and the topic_prefix has taken over its role.

	// edge node descriptor to clientid
	private HashMap<String, String> edge_nodes = new HashMap<>();

	// clientid to edge node descriptor
	private HashMap<String, String> clientids = new HashMap<>();

	// edge node descriptor to device_tokens
	private HashMap<String, HashSet<String>> edge_to_devices = new HashMap<>();

	// edge node descriptor to sequence number
	private HashMap<String, Long> edgeBdSeqs = new HashMap<String, Long>();

	// edge node descriptor to last sequence number
	private HashMap<String, Long> edgeSeqs = new HashMap<>();

	private HashMap<String, List<Metric>> edgeBirthMetrics = new HashMap<String, List<Metric>>();
	private HashMap<String, List<Metric>> deviceBirthMetrics = new HashMap<String, List<Metric>>();

	private HashMap<String, List<Metric>> edgeLastMetrics = new HashMap<String, List<Metric>>();
	private HashMap<String, List<Metric>> deviceLastMetrics = new HashMap<String, List<Metric>>();

	private HashMap<String, Map<Long, String>> edgeAliasMaps = new HashMap<>();

	// host application id to sequence number
	private HashMap<String, Long> hostTimestamps = new HashMap<String, Long>();

	// host application id to MQTT client id
	HashMap<String, String> hostClientids = new HashMap<String, String>();

	// device/edge ids lowercase to original
	HashMap<String, String> lowerTopicPrefixes = new HashMap<String, String>();
	HashMap<String, String> lowerEdgeIds = new HashMap<String, String>();
	HashMap<String, String> lowerDeviceIds = new HashMap<String, String>();

	private Results results = null;

	private boolean ignoreBdSeqNumCheck = false;

	private boolean ignoreSeqNumCheck = false;

	private boolean ignoreDupHostCheck = false;

	private boolean reportedJsonEncodingUnsupported = false;

	private boolean reportedSupersededNamespace = false;

	public Monitor(Results results) {
		logger.info("Sparkplug TCK message monitor 1.0");
		this.results = results;
		clearResults();
	}

	public void clearResults() {
		for (int i = 0; i < testIds.size(); ++i) {
			testResults.put(testIds.get(i), NOT_EXECUTED);
		}
	}

	public void startTest() {
		clearResults();
	}

	public void endTest(Map<String, String> results) {
		clearResults();
	}

	public String getName() {
		return "SparkplugMonitor";
	}

	public String[] getTestIds() {
		return testIds.toArray(new String[0]);
	}

	public void setIgnoreBdSeqNumCheck(boolean ignoreBdSeqNumCheck) {
		this.ignoreBdSeqNumCheck = ignoreBdSeqNumCheck;
	}

	public void setIgnoreSeqNumCheck(boolean ignoreSeqNumCheck) {
		this.ignoreSeqNumCheck = ignoreSeqNumCheck;
	}

	public void setIgnoreDupHostCheck(boolean ignoreDupHostCheck) {
		this.ignoreDupHostCheck = ignoreDupHostCheck;
	}

	/**
	 * @param topicPrefix the topic_prefix the Edge Node publishes under, empty or null when it
	 *        publishes with the namespace at the root of the topic. This is NOT the Sparkplug 3
	 *        group_id, which the topic namespace no longer has.
	 * @param edgeNodeId the edge_node_id
	 * @return whether an Edge Node with that identity has been seen to birth
	 */
	public boolean hasEdgeNode(String topicPrefix, String edgeNodeId) {
		return edge_nodes.containsKey(SparkplugTopic.edgeNodeDescriptor(topicPrefix, edgeNodeId));
	}

	/**
	 * @param topicPrefix the topic_prefix the Edge Node publishes under, empty or null when it
	 *        publishes with the namespace at the root of the topic. This is NOT the Sparkplug 3
	 *        group_id, which the topic namespace no longer has.
	 * @param edgeNodeId the edge_node_id
	 * @param deviceId the device_tokens, / delimited when there is more than one
	 * @return whether that Device has been seen to birth under that Edge Node
	 */
	public boolean hasDevice(String topicPrefix, String edgeNodeId, String deviceId) {
		logger.info("Monitor edge {} ", edge_nodes.keySet().toString());
		String edgeId = SparkplugTopic.edgeNodeDescriptor(topicPrefix, edgeNodeId);
		return edge_to_devices.containsKey(edgeId) && edge_to_devices.get(edgeId).contains(deviceId);
	}

	public TreeMap<String, String> getResults() {
		TreeMap<String, String> labelledResults = new TreeMap<>();
		for (int i = 0; i < testIds.size(); ++i) {
			if (testResults.containsKey(testIds.get(i))) {
				labelledResults.put("Monitor:" + testIds.get(i), testResults.get(testIds.get(i)));
			}
		}
		return labelledResults;
	}

	@Override
	public void onMqttConnectionStart(ConnectionStartInput connectionStartInput) {
		logger.debug("Monitor: Client {} connects.", connectionStartInput.getConnectPacket().getClientId());
	}

	@Override
	public void onAuthenticationSuccessful(AuthenticationSuccessfulInput authenticationSuccessfulInput) {
		logger.debug("Monitor: Client {} authenticated successfully.",
				authenticationSuccessfulInput.getClientInformation().getClientId());
	}

	// onDisconnect is called whenever an MQTT client disconnects from the server,
	// whether that be through an MQTT disconnect or a simple TCP connection break, so
	// under all circumstances.
	@Override
	public void onDisconnect(DisconnectEventInput disconnectEventInput) {
		String clientid = disconnectEventInput.getClientInformation().getClientId();
		logger.debug("Monitor: Client {} disconnected.", clientid);

		String edgeNodeDescriptor = (String) clientids.get(clientid);
		if (edgeNodeDescriptor != null) {
			logger.info("Monitor: removing edge node {} for client id {} on disconnect", edgeNodeDescriptor, clientid);
			if (clientids.remove(clientid) == null) {
				logger.error("Monitor: Error removing clientid {} on disconnect", clientid);
			}
			if (edge_nodes.remove(edgeNodeDescriptor) == null) {
				logger.error("Monitor: Error removing edge node {} on disconnect", edgeNodeDescriptor);
			}

			HashSet<String> devices = (HashSet<String>) edge_to_devices.get(edgeNodeDescriptor);
			logger.debug("Monitor: devices for edge node {} were {}", edgeNodeDescriptor, devices);
			if (edge_to_devices.remove(edgeNodeDescriptor) == null) {
				logger.error("Monitor: Error removing edge node {} from edge_to_devices on disconnect",
						edgeNodeDescriptor);
			}
		}

		if (hostClientids.values().contains(clientid)) {
			// remove hostid - clientid relation
			for (String hostid : hostClientids.keySet()) {
				if (hostClientids.get(hostid).equals(clientid)) {
					hostClientids.remove(hostid);
					break;
				}
			}
		}
	}

	@SpecAssertion(
			section = Sections.PAYLOADS_P_STATE,
			id = ID_PAYLOADS_STATE_BIRTH_PAYLOAD)
	@SpecAssertion(
			section = Sections.PAYLOADS_DESC_NBIRTH,
			id = ID_TOPICS_NBIRTH_BDSEQ_INCREMENT)
	@SpecAssertion(
			section = Sections.PAYLOADS_P_STATE,
			id = ID_PAYLOADS_STATE_WILL_MESSAGE_PAYLOAD)
	@SpecAssertion(
			section = Sections.PAYLOADS_DESC_STATE_DEATH,
			id = ID_HOST_TOPIC_PHID_DEATH_PAYLOAD_TIMESTAMP_CONNECT)
	@SpecAssertion(
			section = Sections.PAYLOADS_DESC_STATE_BIRTH,
			id = ID_HOST_TOPIC_PHID_BIRTH_PAYLOAD)
	@SpecAssertion(
			section = Sections.OPERATIONAL_BEHAVIOR_SPARKPLUG_HOST_APPLICATION_SESSION_ESTABLISHMENT,
			id = ID_OPERATIONAL_BEHAVIOR_HOST_APPLICATION_CONNECT_WILL_PAYLOAD)
	@SpecAssertion(
			section = Sections.OPERATIONAL_BEHAVIOR_EDGE_NODE_SESSION_ESTABLISHMENT,
			id = ID_MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_WILL_MESSAGE_PAYLOAD_BDSEQ)
	@Override
	public void connect(String clientId, ConnectPacket packet) {

		Optional<WillPublishPacket> willPublishPacketOptional = packet.getWillPublish();
		if (willPublishPacketOptional.isPresent()) {
			WillPublishPacket willPublishPacket = willPublishPacketOptional.get();
			String willTopic = willPublishPacket.getTopic();
			SparkplugTopic sparkplugWillTopic = SparkplugTopic.parse(willTopic);
			if (TOPIC_PATH_NDEATH.equals(sparkplugWillTopic.getMessageType())
					&& sparkplugWillTopic.isWellFormed()) {

				// this is an edge node connect
				PayloadOrBuilder payload = Utils.getSparkplugPayload(willPublishPacket, sparkplugWillTopic);
				if (payload == null) {
					return;
				}

				List<Metric> metrics = payload.getContent().getMetricsList();
				String id = sparkplugWillTopic.getEdgeNodeDescriptor();
				ListIterator<Metric> metricIterator = metrics.listIterator();
				while (metricIterator.hasNext()) {
					Metric current = metricIterator.next();
					if (current.getName().equals("bdSeq") && Utils.hasLongValue(current)) {
						long bdseq = Utils.getLongValue(current);
						if (edgeBdSeqs.get(id) != null) {
							if (!ignoreBdSeqNumCheck) {
								if (!setResultIfNotFail(testResults, bdseq == getNextSeq(edgeBdSeqs.get(id)),
										ID_TOPICS_NBIRTH_BDSEQ_INCREMENT, TOPICS_NBIRTH_BDSEQ_INCREMENT)) {
									log(TEST_FAILED_FOR_ASSERTION + ID_TOPICS_NBIRTH_BDSEQ_INCREMENT + ": edge id: "
											+ id);
									log("INFO: Actual bdseq: " + bdseq + " expected bdseq: "
											+ getNextSeq(edgeBdSeqs.get(id)));
								}
								if (!setResultIfNotFail(testResults, bdseq == getNextSeq(edgeBdSeqs.get(id)),
										ID_MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_WILL_MESSAGE_PAYLOAD_BDSEQ,
										MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_WILL_MESSAGE_PAYLOAD_BDSEQ)) {
									log(TEST_FAILED_FOR_ASSERTION
											+ ID_MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_WILL_MESSAGE_PAYLOAD_BDSEQ
											+ ": edge id: " + id);
									log("INFO: Actual bdseq: " + bdseq + " expected bdseq: "
											+ getNextSeq(edgeBdSeqs.get(id)));
								}
							}
						}
						edgeBdSeqs.put(id, bdseq);
					}
				}
			} else if (sparkplugWillTopic.isState() && sparkplugWillTopic.isWellFormed()) {
				String hostid = sparkplugWillTopic.getHostApplicationId();
				ObjectMapper mapper = new ObjectMapper();
				String payloadString = StandardCharsets.UTF_8.decode(willPublishPacket.getPayload().get()).toString();
				boolean isValidPayload = true;
				JsonNode json = null;
				try {
					json = mapper.readTree(payloadString);
				} catch (Exception e) {
					isValidPayload = false;
				}

				if (!isValidPayload) {
					setResultIfNotFail(testResults, isValidPayload, ID_PAYLOADS_STATE_BIRTH_PAYLOAD,
							PAYLOADS_STATE_BIRTH_PAYLOAD);
				} else {
					if (json.has("timestamp")) {
						JsonNode timestampNode = json.get("timestamp");
						long timestamp = -1;
						if (timestampNode.isLong()
								&& Utils.checkUTC(timestampNode.longValue(), results.getConfig().UTCwindow)) {
							timestamp = timestampNode.longValue();
						} else {
							setResultIfNotFail(testResults, false, ID_HOST_TOPIC_PHID_BIRTH_PAYLOAD,
									HOST_TOPIC_PHID_BIRTH_PAYLOAD);
							log(TEST_FAILED_FOR_ASSERTION + ID_HOST_TOPIC_PHID_BIRTH_PAYLOAD + ": host id: " + hostid
									+ " with timestamp=" + timestamp);
							return;
						}

						if (!setResultIfNotFail(testResults,
								timestampNode.isLong()
										&& Utils.checkUTC(timestampNode.longValue(), results.getConfig().UTCwindow),
								ID_HOST_TOPIC_PHID_DEATH_PAYLOAD_TIMESTAMP_CONNECT,
								HOST_TOPIC_PHID_DEATH_PAYLOAD_TIMESTAMP_CONNECT)) {
							log(TEST_FAILED_FOR_ASSERTION + ID_HOST_TOPIC_PHID_DEATH_PAYLOAD_TIMESTAMP_CONNECT
									+ ": host id: " + hostid + " with timestamp=" + timestamp);
						}

						if (hostTimestamps.get(hostid) != null) {
							if (!setResultIfNotFail(testResults, timestamp >= hostTimestamps.get(hostid),
									ID_PAYLOADS_STATE_WILL_MESSAGE_PAYLOAD, PAYLOADS_STATE_WILL_MESSAGE_PAYLOAD)) {
								log(TEST_FAILED_FOR_ASSERTION + ID_PAYLOADS_STATE_WILL_MESSAGE_PAYLOAD + ": host id: "
										+ hostid + " received timestamp=" + timestamp + " expected >= "
										+ hostTimestamps.get(hostid));
							}
							if (!setResultIfNotFail(testResults, timestamp >= hostTimestamps.get(hostid),
									ID_PAYLOADS_STATE_WILL_MESSAGE_PAYLOAD,
									HOST_TOPIC_PHID_DEATH_PAYLOAD_TIMESTAMP_CONNECT)) {
								log(TEST_FAILED_FOR_ASSERTION + ID_PAYLOADS_STATE_WILL_MESSAGE_PAYLOAD + ": host id: "
										+ hostid + " received timestamp=" + timestamp + " expected >= "
										+ hostTimestamps.get(hostid));
							}
							if (!setResultIfNotFail(testResults, timestamp >= hostTimestamps.get(hostid),
									ID_HOST_TOPIC_PHID_BIRTH_PAYLOAD, HOST_TOPIC_PHID_BIRTH_PAYLOAD)) {
								log(TEST_FAILED_FOR_ASSERTION + ID_HOST_TOPIC_PHID_BIRTH_PAYLOAD + ": host id: "
										+ hostid + " received timestamp=" + timestamp + " expected >= "
										+ hostTimestamps.get(hostid));
							}
							if (!setResultIfNotFail(testResults, timestamp >= hostTimestamps.get(hostid),
									ID_OPERATIONAL_BEHAVIOR_HOST_APPLICATION_CONNECT_WILL_PAYLOAD,
									OPERATIONAL_BEHAVIOR_HOST_APPLICATION_CONNECT_WILL_PAYLOAD)) {
								log(TEST_FAILED_FOR_ASSERTION
										+ ID_OPERATIONAL_BEHAVIOR_HOST_APPLICATION_CONNECT_WILL_PAYLOAD + ": host id: "
										+ hostid + " received timestamp=" + timestamp + " expected >= "
										+ hostTimestamps.get(hostid));
							}
						}
						hostTimestamps.put(hostid, (long) timestamp);

					}
				}
			}
		}
	}

	// disconnect is only called for the receipt of an MQTT disconnect packet
	@Override
	public void disconnect(String clientId, DisconnectPacket packet) {

	}

	@Override
	public void subscribe(String clientId, SubscribePacket packet) {

	}

	@SpecAssertion(
			section = Sections.PAYLOADS_P_PAYLOAD,
			id = ID_PAYLOADS_TIMESTAMP_IN_UTC)
	@SpecAssertion(
			section = Sections.TOPICS_NAMESPACE_ELEMENT,
			id = ID_TOPIC_STRUCTURE_NAMESPACE_A)
	@Override
	public void publish(String clientId, PublishPacket packet) {

		String topic = packet.getTopic();

		// Sparkplug 4 topics are [topic_prefix/]namespace/message_type/edge_node_id with optional
		// trailing device_tokens, so neither the namespace nor the Device identity sits at a known
		// topic level. Parse rather than index, and test the parsed namespace rather than the start
		// of the topic string: a startsWith test misses every prefixed topic.
		final SparkplugTopic sparkplugTopic = SparkplugTopic.parse(topic);

		if (!sparkplugTopic.isSparkplug()) {
			// Sparkplug A and Sparkplug B are both superseded namespaces in Sparkplug 4. Flag either
			// one as a failure of the namespace assertion rather than letting it fall through
			// unreported, since a device still publishing on spBv1.0 is the most likely way this
			// MUST is violated. Only the first level can be the namespace of such a topic: neither
			// superseded version defined a topic_prefix. Testing every level instead would fail a
			// conforming Sparkplug 4 topic whose device_token happens to read 'spBv1.0', which
			// tck-id-topics-device-tokens-valid permits.
			if (SparkplugTopic.isSupersededNamespace(sparkplugTopic.getLevels().get(0))) {
				testResult(ID_TOPIC_STRUCTURE_NAMESPACE_A, setResult(false, TOPIC_STRUCTURE_NAMESPACE_A));
				// Report once rather than per message: log() publishes to the TCK log topic, and a
				// superseded Edge Node left connected publishes at its scan rate.
				if (!reportedSupersededNamespace) {
					reportedSupersededNamespace = true;
					log("Warning - superseded Sparkplug namespace received: "
							+ sparkplugTopic.getLevels().get(0));
				}
			}
			return;
		}

		if (TOPIC_ROOT_SP_JV_4_0.equals(sparkplugTopic.getNamespace())) {
			// spJv4.0 is a valid Sparkplug 4 namespace, so this is not an assertion failure. The
			// TCK cannot decode the JSON encoding yet, so the message is not examined. Say so once
			// rather than per message: otherwise every assertion comes back NOT EXECUTED with no
			// indication why, and a JSON publisher reports at rate. See issue #641.
			if (!reportedJsonEncodingUnsupported) {
				reportedJsonEncodingUnsupported = true;
				log("Note - " + TOPIC_ROOT_SP_JV_4_0
						+ " message received; the TCK does not yet test the JSON encoding, so these "
						+ "messages are not examined and their assertions remain NOT EXECUTED");
			}
			return;
		}

		checkTopic(sparkplugTopic);

		if (sparkplugTopic.isState()) {
			if (sparkplugTopic.isWellFormed() && packet.getPayload().isPresent()) {
				String payloadString = StandardCharsets.UTF_8.decode(packet.getPayload().get()).toString();
				handleSTATE(clientId, sparkplugTopic, payloadString);
			}
			return;
		}

		if (!sparkplugTopic.isWellFormed()) {
			// checkTopic has already recorded why. Nothing downstream can key state off a
			// topic that does not identify an Edge Node, so stop here rather than guess.
			return;
		}

		final String message_type = sparkplugTopic.getMessageType();
		final String device_id = sparkplugTopic.getDeviceId();
		final String topicPrefix = sparkplugTopic.getTopicPrefix();

		// The topic_prefix combined with the edge_node_id is what is unique across the
		// infrastructure (tck-id-topic-structure-namespace-unique-edge-node-descriptor), so the
		// descriptor and not the edge_node_id alone is what state is keyed on.
		final String edgeNodeDescriptor = sparkplugTopic.getEdgeNodeDescriptor();

		PayloadOrBuilder payload = Utils.getSparkplugPayload(packet, sparkplugTopic);
		if (payload == null) {
			// No payload, or one the Protocol Buffers decoder rejected. There is nothing to check
			// and nothing downstream can use, so stop rather than dereference it.
			return;
		}

		if (payload.getHeader().hasTimestamp()) {
			setResultIfNotFail(testResults, checkUTC(payload.getHeader().getTimestamp(), results.getConfig().UTCwindow),
					ID_PAYLOADS_TIMESTAMP_IN_UTC, PAYLOADS_TIMESTAMP_IN_UTC);
		}

		// if we have more than one MQTT client id with the same edge node id then it's an error
		if (message_type.equals(TOPIC_PATH_NBIRTH)) {
			handleNBIRTH(topicPrefix, edgeNodeDescriptor, clientId, payload);
		} else if (message_type.equals(TOPIC_PATH_NDEATH)) {
			handleNDEATH(topicPrefix, edgeNodeDescriptor, clientId);
		} else if (message_type.equals(TOPIC_PATH_NDATA)) {
			handleNDATA(topicPrefix, edgeNodeDescriptor, payload);
		} else if (message_type.equals(TOPIC_PATH_DBIRTH)) {
			handleDBIRTH(topicPrefix, edgeNodeDescriptor, device_id, payload);
		} else if (message_type.equals(TOPIC_PATH_DDEATH)) {
			handleDDEATH(topicPrefix, edgeNodeDescriptor, device_id, payload);
		} else if (message_type.equals(TOPIC_PATH_DDATA)) {
			handleDDATA(topicPrefix, edgeNodeDescriptor, device_id, payload);
		} else {
			logger.info("Monitor: *** {} *** {} {}", message_type, edgeNodeDescriptor,
					(device_id == null) ? "" : device_id);
		}
	}

	private void testResult(String id, String state) {
		// Don't override a failing test fail
		if (testResults.get(id) != null && !((String) testResults.get(id)).startsWith(FAIL)) {
			testResults.put(id, state);
		}
	}

	@SpecAssertion(
			section = Sections.TOPICS_SPARKPLUG_TOPIC_NAMESPACE_ELEMENTS,
			id = ID_TOPIC_STRUCTURE)
	@SpecAssertion(
			section = Sections.INTRODUCTION_SPARKPLUG_IDS,
			id = ID_INTRO_TOPIC_PREFIX_STRING)
	@SpecAssertion(
			section = Sections.INTRODUCTION_SPARKPLUG_IDS,
			id = ID_INTRO_TOPIC_PREFIX_CHARS)
	@SpecAssertion(
			section = Sections.INTRODUCTION_SPARKPLUG_IDS,
			id = ID_INTRO_EDGE_NODE_ID_STRING)
	@SpecAssertion(
			section = Sections.INTRODUCTION_SPARKPLUG_IDS,
			id = ID_INTRO_EDGE_NODE_ID_CHARS)
	@SpecAssertion(
			section = Sections.INTRODUCTION_SPARKPLUG_IDS,
			id = ID_INTRO_DEVICE_TOKENS_STRING)
	@SpecAssertion(
			section = Sections.INTRODUCTION_SPARKPLUG_IDS,
			id = ID_INTRO_DEVICE_TOKENS_CHARS)
	@SpecAssertion(
			section = Sections.TOPICS_TOPIC_PREFIX_ELEMENT,
			id = ID_TOPIC_STRUCTURE_NAMESPACE_VALID_TOPIC_PREFIX)
	@SpecAssertion(
			section = Sections.TOPICS_EDGE_NODE_ID_ELEMENT,
			id = ID_TOPIC_STRUCTURE_NAMESPACE_VALID_EDGE_NODE_ID)
	@SpecAssertion(
			section = Sections.TOPICS_DEVICE_TOKENS_ELEMENT,
			id = ID_TOPICS_DEVICE_TOKENS_VALID)
	@SpecAssertion(
			section = Sections.TOPICS_DEVICE_TOKENS_ELEMENT,
			id = ID_TOPICS_DEVICE_TOKENS_D_VERBS)
	@SpecAssertion(
			section = Sections.TOPICS_DEVICE_TOKENS_ELEMENT,
			id = ID_TOPICS_DEVICE_TOKENS_N_VERBS)
	public void checkTopic(SparkplugTopic topic) {
		if (topic.isState()) {
			// STATE is namespace/STATE/sparkplug_host_id, never prefixed and with nothing after the
			// sparkplug_host_id.
			testResult(ID_TOPIC_STRUCTURE, setResult(topic.isWellFormed(), TOPIC_STRUCTURE));
			return;
		}

		if (topic.getMessageType() == null || topic.getEdgeNodeId() == null) {
			testResult(ID_TOPIC_STRUCTURE, setResult(false, "(too few topic elements)"));
			return;
		}

		// The device_tokens are bound to the message_type verb: a Device verb carries one or more,
		// an Edge Node verb carries none.
		switch (topic.getScope()) {
			case DEVICE :
				testResult(ID_TOPICS_DEVICE_TOKENS_D_VERBS,
						setResult(!topic.getDeviceTokens().isEmpty(), TOPICS_DEVICE_TOKENS_D_VERBS));
				break;
			case NODE :
				testResult(ID_TOPICS_DEVICE_TOKENS_N_VERBS,
						setResult(topic.getDeviceTokens().isEmpty(), TOPICS_DEVICE_TOKENS_N_VERBS));
				break;
			default :
				// REBIRTH has the shape of an Edge Node message but is not one of the 'N' verbs
				// the device_tokens assertion enumerates, so neither assertion applies to it.
				break;
		}
		testResult(ID_TOPIC_STRUCTURE, setResult(topic.isWellFormed(), TOPIC_STRUCTURE));

		// Each topic_prefix level is checked on its own: the prefix is zero or more MQTT topic
		// levels, and the / that separates them is not a reserved character within the prefix.
		//
		// The same rule's "a topic_prefix level MUST NOT equal the namespace element string" clause
		// is not checked here, because it cannot be: which levels are the topic_prefix is decided
		// by where the namespace element is, so no parsed prefix level can ever equal it. A topic
		// that violates the clause still fails, as a malformed one under tck-id-topic-structure,
		// because the level after the namespace is then not a message_type verb. See the
		// SparkplugTopic class javadoc.
		boolean result = true;
		for (final String level : topic.getTopicPrefixLevels()) {
			if (!checkUTF8String(level)) {
				result = false;
				testResult(ID_INTRO_TOPIC_PREFIX_STRING, setResult(false, INTRO_TOPIC_PREFIX_STRING));
			}
			if (!checkMQTTChars(level)) {
				result = false;
				testResult(ID_INTRO_TOPIC_PREFIX_CHARS, setResult(false, INTRO_TOPIC_PREFIX_CHARS));
			}
		}
		// Only recorded when a topic_prefix is present. The assertion is written "when present",
		// so scoring it on a topic that carries no prefix would report a PASS for a rule against
		// which nothing was checked, as the device_tokens handling below already avoids.
		if (!topic.getTopicPrefixLevels().isEmpty()) {
			testResult(ID_TOPIC_STRUCTURE_NAMESPACE_VALID_TOPIC_PREFIX,
					setResult(result, TOPIC_STRUCTURE_NAMESPACE_VALID_TOPIC_PREFIX));
		}

		final String edgeNodeId = topic.getEdgeNodeId();
		result = true;
		if (!checkUTF8String(edgeNodeId)) {
			result = false;
			testResult(ID_INTRO_EDGE_NODE_ID_STRING, setResult(false, INTRO_EDGE_NODE_ID_STRING));
		}
		if (!checkMQTTChars(edgeNodeId)) {
			result = false;
			testResult(ID_INTRO_EDGE_NODE_ID_CHARS, setResult(false, INTRO_EDGE_NODE_ID_CHARS));
		}
		testResult(ID_TOPIC_STRUCTURE_NAMESPACE_VALID_EDGE_NODE_ID,
				setResult(result, TOPIC_STRUCTURE_NAMESPACE_VALID_EDGE_NODE_ID));

		if (!topic.getDeviceTokens().isEmpty()) {
			result = true;
			for (final String deviceToken : topic.getDeviceTokens()) {
				if (!checkUTF8String(deviceToken)) {
					result = false;
					testResult(ID_INTRO_DEVICE_TOKENS_STRING, setResult(false, INTRO_DEVICE_TOKENS_STRING));
				}
				if (!checkMQTTChars(deviceToken)) {
					result = false;
					testResult(ID_INTRO_DEVICE_TOKENS_CHARS, setResult(false, INTRO_DEVICE_TOKENS_CHARS));
				}
			}
			testResult(ID_TOPICS_DEVICE_TOKENS_VALID, setResult(result, TOPICS_DEVICE_TOKENS_VALID));
		}
	}

	private boolean checkUTF8String(String inString) {
		// MUST be a valid UTF-8 string

		byte[] bytes = inString.getBytes(StandardCharsets.UTF_8);

		String utf8EncodedString = new String(bytes, StandardCharsets.UTF_8);

		boolean rc = false;
		if (inString.equals(utf8EncodedString)) {
			rc = true;
		}
		return rc;
	}

	private boolean checkMQTTChars(String inString) {
		// MUST not use reserved characters of + (plus), / (forward slash), and # (number sign).
		boolean rc = true;
		if ((inString.indexOf('+') != -1) || (inString.indexOf('/') != -1) || (inString.indexOf('#') != -1)) {
			rc = false;
		}
		return rc;
	}

	@SpecAssertion(
			section = Sections.TOPICS_EDGE_NODE_ID_ELEMENT,
			id = ID_TOPIC_STRUCTURE_NAMESPACE_UNIQUE_EDGE_NODE_DESCRIPTOR)
	@SpecAssertion(
			section = Sections.PAYLOADS_P_NBIRTH,
			id = ID_PAYLOADS_NBIRTH_SEQ)
	@SpecAssertion(
			section = Sections.PAYLOADS_P_NBIRTH,
			id = ID_PAYLOADS_NBIRTH_EDGE_NODE_DESCRIPTOR)
	@SpecAssertion(
			section = Sections.OPERATIONAL_BEHAVIOR_DATA_PUBLISH,
			id = ID_OPERATIONAL_BEHAVIOR_DATA_PUBLISH_NBIRTH_ORDER)
	@SpecAssertion(
			section = Sections.OPERATIONAL_BEHAVIOR_CASE_SENSITIVITY,
			id = ID_CASE_SENSITIVITY_SPARKPLUG_IDS)
	private void handleNBIRTH(String topicPrefix, String edgeNodeDescriptor, String clientId,
			PayloadOrBuilder payload) {
		// is_historical moved from Metric to the payload Header in Sparkplug 4.0.0: a payload reports
		// current values or past ones, never a mixture, so the check is made once per message
		final boolean isHistoricalPayload = payload.hasHeader() && payload.getHeader().getIsHistorical();
		logger.info("Monitor: *** NBIRTH *** {}/{} {}", topicPrefix, edgeNodeDescriptor, clientId);
		String client_id = (String) edge_nodes.get(edgeNodeDescriptor);
		if (client_id != null && !client_id.equals(clientId)) {
			logger.error("Monitor: two clientids {} {} using the same topic_prefix/edge_node_id {}", client_id,
					clientId, edgeNodeDescriptor);
			testResults.put(ID_TOPIC_STRUCTURE_NAMESPACE_UNIQUE_EDGE_NODE_DESCRIPTOR,
					setResult(false, TOPIC_STRUCTURE_NAMESPACE_UNIQUE_EDGE_NODE_DESCRIPTOR));

			testResults.put(ID_PAYLOADS_NBIRTH_EDGE_NODE_DESCRIPTOR,
					setResult(false, PAYLOADS_NBIRTH_EDGE_NODE_DESCRIPTOR));
		} else {
			logger.info("Monitor: adding edge node {} for client id {} on NBIRTH", edgeNodeDescriptor, clientId);
			edge_nodes.put(edgeNodeDescriptor, clientId);
			clientids.put(clientId, edgeNodeDescriptor);
			edge_to_devices.put(edgeNodeDescriptor, new HashSet<String>());
		}

		boolean lowerResult = true;

		// A topic_prefix of zero levels has no case to differ in, so only a prefixed topic is
		// compared against the prefixes already seen.
		if (!topicPrefix.isEmpty()) {
			String lowTopicPrefix = topicPrefix.toLowerCase();
			if (lowerTopicPrefixes.containsKey(lowTopicPrefix)) {
				lowerResult = topicPrefix.equals(lowerTopicPrefixes.get(lowTopicPrefix));
			} else {
				lowerTopicPrefixes.put(lowTopicPrefix, topicPrefix);
			}
			setShouldResultIfNotFail(testResults, lowerResult, ID_CASE_SENSITIVITY_SPARKPLUG_IDS,
					CASE_SENSITIVITY_SPARKPLUG_IDS + " topic prefixes: " + topicPrefix + " "
							+ lowerTopicPrefixes.get(lowTopicPrefix));
		}

		String lowEdgeId = edgeNodeDescriptor.toLowerCase();
		if (lowerEdgeIds.containsKey(lowEdgeId)) {
			lowerResult = edgeNodeDescriptor.equals(lowerEdgeIds.get(lowEdgeId));
		} else {
			lowerEdgeIds.put(lowEdgeId, edgeNodeDescriptor);
		}
		setShouldResultIfNotFail(testResults, lowerResult, ID_CASE_SENSITIVITY_SPARKPLUG_IDS,
				CASE_SENSITIVITY_SPARKPLUG_IDS + " edge ids: " + edgeNodeDescriptor + " "
						+ lowerEdgeIds.get(lowEdgeId));

		String id = edgeNodeDescriptor;
		if (payload.getHeader().hasSeq()) {
			if (!Utils.isValidSeq(payload.getHeader().getSeq())) {
				testResults.put(ID_PAYLOADS_NBIRTH_SEQ, setResult(false, PAYLOADS_NBIRTH_SEQ));
			} else {
				testResults.put(ID_PAYLOADS_NBIRTH_SEQ, setResult(true, PAYLOADS_NBIRTH_SEQ));
			}
			edgeSeqs.put(id, payload.getHeader().getSeq());
		} else {
			testResults.put(ID_PAYLOADS_NBIRTH_SEQ, setResult(false, PAYLOADS_NBIRTH_SEQ));
		}

		if (payload != null) {
			edgeBirthMetrics.put(id, payload.getContent().getMetricsList());

			long lastHistoricalTimestamp = 0L;
			List<Metric> metrics = payload.getContent().getMetricsList();
			ListIterator<Metric> metricIterator = metrics.listIterator();
			boolean aliasMapInitialized = false;
			while (metricIterator.hasNext()) {
				Metric current = metricIterator.next();

				if (current.hasAlias()) {
					Map<Long, String> aliasMap = edgeAliasMaps.get(id);
					if (!aliasMapInitialized) {
						aliasMap = edgeAliasMaps.computeIfAbsent(id, (k) -> new HashMap<>());
						aliasMap.clear();
						aliasMapInitialized = true;
					}

					logger.debug("Creating alias: {} -> {}", current.getAlias(), current.getName());
					aliasMap.put(current.getAlias(), current.getName());
				}

				if (!isHistoricalPayload) {
					if (!setResultIfNotFail(testResults, current.getTimestamp() >= lastHistoricalTimestamp,
							ID_OPERATIONAL_BEHAVIOR_DATA_PUBLISH_NBIRTH_ORDER,
							OPERATIONAL_BEHAVIOR_DATA_PUBLISH_NBIRTH_ORDER)) {
						log(TEST_FAILED_FOR_ASSERTION + ID_OPERATIONAL_BEHAVIOR_DATA_PUBLISH_NBIRTH_ORDER
								+ ": metric name: " + current.getName());
					}
					lastHistoricalTimestamp = current.getTimestamp();
				}
			}
		}
	}

	@SpecAssertion(
			section = Sections.TOPICS_EDGE_NODE_ID_ELEMENT,
			id = ID_TOPIC_STRUCTURE_NAMESPACE_UNIQUE_EDGE_NODE_DESCRIPTOR)
	@SpecAssertion(
			section = Sections.PAYLOADS_P_NBIRTH,
			id = ID_PAYLOADS_NBIRTH_EDGE_NODE_DESCRIPTOR)

	private void handleNDEATH(String topicPrefix, String edgeNodeDescriptor, String clientId) {
		logger.info("Monitor: *** NDEATH *** {}/{} {}", topicPrefix, edgeNodeDescriptor, clientId);
		String found_client_id = (String) edge_nodes.get(edgeNodeDescriptor);

		if (found_client_id != null && !found_client_id.equals(clientId)) {
			logger.error("Monitor: two clientids {} {} using the same topic_prefix/edge_node_id {}", found_client_id,
					clientId, edgeNodeDescriptor);
			testResults.put(ID_TOPIC_STRUCTURE_NAMESPACE_UNIQUE_EDGE_NODE_DESCRIPTOR,
					setResult(false, TOPIC_STRUCTURE_NAMESPACE_UNIQUE_EDGE_NODE_DESCRIPTOR));

			testResults.put(ID_PAYLOADS_NBIRTH_EDGE_NODE_DESCRIPTOR,
					setResult(false, PAYLOADS_NBIRTH_EDGE_NODE_DESCRIPTOR));
		} else {
			logger.info("Monitor: removing edge node {} for client id {} on NDEATH", edgeNodeDescriptor, clientId);
			if (clientids.remove(clientId) == null) {
				logger.info("Monitor: Error removing clientid {} on NDEATH", clientId);
			}
			if (edge_nodes.remove(edgeNodeDescriptor) == null) {
				logger.info("Monitor: Error removing edge node {} on NDEATH", edgeNodeDescriptor);
			}

			HashSet<String> devices = (HashSet<String>) edge_to_devices.get(edgeNodeDescriptor);
			logger.info("Monitor: devices for edge node {} were {}", edgeNodeDescriptor, devices);
			if (edge_to_devices.remove(edgeNodeDescriptor) == null) {
				logger.error("Monitor: Error removing edge node {} from edge_to_devices on disconnect",
						edgeNodeDescriptor);
			}
		}

		String id = edgeNodeDescriptor;
		edgeSeqs.remove(id);
	}

	@SpecAssertion(
			section = Sections.PAYLOADS_P_NDATA,
			id = ID_PAYLOADS_NDATA_SEQ_INC)
	@SpecAssertion(
			section = Sections.PAYLOADS_DESC_NBIRTH,
			id = ID_TOPICS_NBIRTH_METRIC_REQS)
	@SpecAssertion(
			section = Sections.PAYLOADS_DESC_NBIRTH,
			id = ID_TOPICS_NMETA_TEMPLATES)
	@SpecAssertion(
			section = Sections.OPERATIONAL_BEHAVIOR_DATA_PUBLISH,
			id = ID_OPERATIONAL_BEHAVIOR_DATA_PUBLISH_NBIRTH)
	@SpecAssertion(
			section = Sections.OPERATIONAL_BEHAVIOR_DATA_PUBLISH,
			id = ID_OPERATIONAL_BEHAVIOR_DATA_PUBLISH_NBIRTH_ORDER)
	@SpecAssertion(
			section = Sections.OPERATIONAL_BEHAVIOR_DATA_PUBLISH,
			id = ID_OPERATIONAL_BEHAVIOR_DATA_PUBLISH_NBIRTH_CHANGE)
	@SpecAssertion(
			section = Sections.PRINCIPLES_REPORT_BY_EXCEPTION,
			id = ID_PRINCIPLES_RBE_RECOMMENDED)
	@SpecAssertion(
			section = Sections.PAYLOADS_P_PAYLOAD,
			id = ID_PAYLOADS_SEQUENCE_NUM_INCREMENTING)
	private void handleNDATA(String topicPrefix, String edgeNodeDescriptor, PayloadOrBuilder payload) {
		// is_historical moved from Metric to the payload Header in Sparkplug 4.0.0: a payload reports
		// current values or past ones, never a mixture, so the check is made once per message
		final boolean isHistoricalPayload = payload.hasHeader() && payload.getHeader().getIsHistorical();
		logger.info("Monitor: *** NDATA *** {}/{}", topicPrefix, edgeNodeDescriptor);

		boolean correct_seq = false;
		if (payload.getHeader().hasSeq()) {
			String id = edgeNodeDescriptor;
			if (edgeSeqs.get(id) != null) {
				long expectedSeq = getNextSeq((Long) edgeSeqs.get(id));
				if (payload.getHeader().getSeq() == expectedSeq) {
					correct_seq = true;
				}
			}
			edgeSeqs.put(id, payload.getHeader().getSeq());
		}
		if (ignoreSeqNumCheck) {
			setResultIfNotFail(testResults, true, ID_PAYLOADS_NDATA_SEQ_INC, PAYLOADS_NDATA_SEQ_INC);
			setResultIfNotFail(testResults, true, ID_PAYLOADS_SEQUENCE_NUM_INCREMENTING,
					PAYLOADS_SEQUENCE_NUM_INCREMENTING);
		} else {
			setResultIfNotFail(testResults, correct_seq, ID_PAYLOADS_NDATA_SEQ_INC, PAYLOADS_NDATA_SEQ_INC);
			setResultIfNotFail(testResults, correct_seq, ID_PAYLOADS_SEQUENCE_NUM_INCREMENTING,
					PAYLOADS_SEQUENCE_NUM_INCREMENTING);
		}

		long lastHistoricalTimestamp = 0L;
		List<Metric> metrics = payload.getContent().getMetricsList();
		String id = edgeNodeDescriptor;
		ListIterator<Metric> metricIterator = metrics.listIterator();
		while (metricIterator.hasNext()) {
			Metric current = metricIterator.next();

			// Get the metric name if aliases are used and set it as needed
			String currentMetricName = current.getName();
			if (!current.hasName() && current.hasAlias()) {
				currentMetricName = edgeAliasMaps.get(id).get(current.getAlias());
				logger.debug("Got currentMetricName from alias: {} -> {}", current.getAlias(), currentMetricName);
			}

			List<Metric> birthMetrics = edgeBirthMetrics.get(id);
			if (birthMetrics != null) {
				boolean found = false;
				// look for the current metric name in the birth metrics
				for (Metric birth : birthMetrics) {
					if (birth.getName().equals(currentMetricName)) {
						found = true;
						break;
					}
				}

				if (!setResultIfNotFail(testResults, found, ID_TOPICS_NBIRTH_METRIC_REQS, TOPICS_NBIRTH_METRIC_REQS)) {
					log(TEST_FAILED_FOR_ASSERTION + ID_TOPICS_NBIRTH_METRIC_REQS + ": metric name: "
							+ currentMetricName);
				}
				if (!setResultIfNotFail(testResults, found, ID_OPERATIONAL_BEHAVIOR_DATA_PUBLISH_NBIRTH,
						OPERATIONAL_BEHAVIOR_DATA_PUBLISH_NBIRTH)) {
					log(TEST_FAILED_FOR_ASSERTION + ID_OPERATIONAL_BEHAVIOR_DATA_PUBLISH_NBIRTH + ": metric name: "
							+ currentMetricName);
				}
			}

			if (current.getDatatype() == DataType.Template) {
				if (current.getValue().hasTemplateValue()) {
					Template template = current.getValue().getTemplateValue();
					// instances must have a reference
					if (template.hasTemplateRef()) {
						boolean found = false;
						String templateName = template.getTemplateRef();
						// look for the template in the birth metrics
						for (Metric birth : birthMetrics) {
							if (birth.getName().equals(templateName)) {

								if (birth.getValue().hasTemplateValue()) {
									Template templatedef = birth.getValue().getTemplateValue();
									if (templatedef.hasIsDefinition() && templatedef.hasIsDefinition()
											&& !templatedef.hasTemplateRef()) {
										found = true;
										break;
									}
								}

							}
						}
						if (!setResultIfNotFail(testResults, found, ID_TOPICS_NMETA_TEMPLATES,
								TOPICS_NMETA_TEMPLATES)) {
							log(TEST_FAILED_FOR_ASSERTION + ID_TOPICS_NMETA_TEMPLATES + ": metric name: "
									+ currentMetricName);
						}
					}
				}
			}

			if (!isHistoricalPayload) {
				if (!setResultIfNotFail(testResults, current.getTimestamp() >= lastHistoricalTimestamp,
						ID_OPERATIONAL_BEHAVIOR_DATA_PUBLISH_NBIRTH_ORDER,
						OPERATIONAL_BEHAVIOR_DATA_PUBLISH_NBIRTH_ORDER)) {
					log(TEST_FAILED_FOR_ASSERTION + ID_OPERATIONAL_BEHAVIOR_DATA_PUBLISH_NBIRTH_ORDER
							+ ": metric name: " + currentMetricName);
				}
				lastHistoricalTimestamp = current.getTimestamp();
			}

			List<Metric> lastMetrics = edgeLastMetrics.get(id);
			if (lastMetrics != null) {
				boolean found = false;
				// look for the current metric name in the last metrics
				for (Metric last : lastMetrics) {
					// Get the metric name if aliases are used and set it as needed
					String lastMetricName = last.getName();
					if (!last.hasName() && last.hasAlias()) {
						lastMetricName = edgeAliasMaps.get(id).get(last.getAlias());
					}

					if (lastMetricName.equals(currentMetricName)) {
						found = true;

						if (!setShouldResultIfNotFail(testResults, !metricsEqual(current, last),
								ID_OPERATIONAL_BEHAVIOR_DATA_PUBLISH_NBIRTH_CHANGE,
								OPERATIONAL_BEHAVIOR_DATA_PUBLISH_NBIRTH_CHANGE)) {
							log(TEST_FAILED_FOR_ASSERTION + ID_OPERATIONAL_BEHAVIOR_DATA_PUBLISH_NBIRTH_CHANGE
									+ ": metric name: " + currentMetricName);
						}
						if (!setShouldResultIfNotFail(testResults, !metricsEqual(current, last),
								ID_PRINCIPLES_RBE_RECOMMENDED, PRINCIPLES_RBE_RECOMMENDED)) {
							log(TEST_FAILED_FOR_ASSERTION + ID_PRINCIPLES_RBE_RECOMMENDED + ": metric name: "
									+ currentMetricName);
						}
						break;
					}
				}
			}
		}
		edgeLastMetrics.put(id, metrics);
	}

	@SpecAssertion(
			section = Sections.INTRODUCTION_SPARKPLUG_IDS,
			id = ID_INTRO_EDGE_NODE_ID_UNIQUENESS)
	// TODO(#598): device_id UNIQUE / DUPLICATE-ACROSS-EDGE-NODE @SpecAssertions removed with the
	// device_id element; re-add device_tokens coverage when the TCK topic model is updated.
	@SpecAssertion(
			section = Sections.PAYLOADS_P_DBIRTH,
			id = ID_PAYLOADS_DBIRTH_SEQ_INC)
	@SpecAssertion(
			section = Sections.OPERATIONAL_BEHAVIOR_DEVICE_SESSION_ESTABLISHMENT,
			id = ID_MESSAGE_FLOW_DEVICE_BIRTH_PUBLISH_DBIRTH_PAYLOAD_SEQ)
	@SpecAssertion(
			section = Sections.OPERATIONAL_BEHAVIOR_DATA_PUBLISH,
			id = ID_OPERATIONAL_BEHAVIOR_DATA_PUBLISH_DBIRTH_ORDER)
	@SpecAssertion(
			section = Sections.OPERATIONAL_BEHAVIOR_CASE_SENSITIVITY,
			id = ID_CASE_SENSITIVITY_SPARKPLUG_IDS)
	private void handleDBIRTH(String topicPrefix, String edgeNodeDescriptor, String device_id,
			PayloadOrBuilder payload) {
		// is_historical moved from Metric to the payload Header in Sparkplug 4.0.0: a payload reports
		// current values or past ones, never a mixture, so the check is made once per message
		final boolean isHistoricalPayload = payload.hasHeader() && payload.getHeader().getIsHistorical();
		logger.info("Monitor: *** DBIRTH *** {}/{}/{}", topicPrefix, edgeNodeDescriptor, device_id);
		if (!edge_to_devices.keySet().contains(edgeNodeDescriptor)) {
			logger.error("Monitor: DBIRTH before NBIRTH");
		} else {
			HashSet<String> devices = (HashSet<String>) edge_to_devices.get(edgeNodeDescriptor);
			if (devices.contains(device_id)) {
				logger.error("Monitor: edge_node {} using device_id {} twice", edgeNodeDescriptor, device_id);
				// TODO(#598): device_id UNIQUE statement removed; re-implement for device_tokens.
				testResults.put(ID_INTRO_EDGE_NODE_ID_UNIQUENESS, setResult(false, INTRO_EDGE_NODE_ID_UNIQUENESS));
			} else {
				// TODO(#598): device_id DUPLICATE-ACROSS-EDGE-NODE (MAY) statement removed; re-implement
				// for device_tokens.
				logger.info("Monitor: adding device id {} for edge node id {} on DBIRTH", device_id,
						edgeNodeDescriptor);
				devices.add(device_id);
			}
		}

		boolean lowerResult = true;

		// A topic_prefix of zero levels has no case to differ in, so only a prefixed topic is
		// compared against the prefixes already seen.
		if (!topicPrefix.isEmpty()) {
			String lowTopicPrefix = topicPrefix.toLowerCase();
			if (lowerTopicPrefixes.containsKey(lowTopicPrefix)) {
				lowerResult = topicPrefix.equals(lowerTopicPrefixes.get(lowTopicPrefix));
			} else {
				lowerTopicPrefixes.put(lowTopicPrefix, topicPrefix);
			}
			setShouldResultIfNotFail(testResults, lowerResult, ID_CASE_SENSITIVITY_SPARKPLUG_IDS,
					CASE_SENSITIVITY_SPARKPLUG_IDS + " topic prefixes: " + topicPrefix + " "
							+ lowerTopicPrefixes.get(lowTopicPrefix));
		}

		String lowEdgeId = edgeNodeDescriptor.toLowerCase();
		if (lowerEdgeIds.containsKey(lowEdgeId)) {
			lowerResult = edgeNodeDescriptor.equals(lowerEdgeIds.get(lowEdgeId));
		} else {
			lowerEdgeIds.put(lowEdgeId, edgeNodeDescriptor);
		}
		setShouldResultIfNotFail(testResults, lowerResult, ID_CASE_SENSITIVITY_SPARKPLUG_IDS,
				CASE_SENSITIVITY_SPARKPLUG_IDS + " edge ids: " + edgeNodeDescriptor + " "
						+ lowerEdgeIds.get(lowEdgeId));

		String lowDeviceId = device_id.toLowerCase();
		if (lowerDeviceIds.containsKey(lowDeviceId)) {
			lowerResult = device_id.equals(lowerDeviceIds.get(lowDeviceId));
		} else {
			lowerDeviceIds.put(lowDeviceId, device_id);
		}
		setShouldResultIfNotFail(testResults, lowerResult, ID_CASE_SENSITIVITY_SPARKPLUG_IDS,
				CASE_SENSITIVITY_SPARKPLUG_IDS + " device ids: " + device_id + " " + lowerDeviceIds.get(lowDeviceId));

		// record sequence numbers for checking
		if (payload.getHeader().hasSeq()) {
			String id = edgeNodeDescriptor;

			if (edgeSeqs.get(id) != null) {
				long expectedSeq = getNextSeq((Long) edgeSeqs.get(id));
				if (payload.getHeader().getSeq() == expectedSeq) {
					if (testResults.get(ID_PAYLOADS_DBIRTH_SEQ_INC) == null) {
						testResults.put(ID_PAYLOADS_DBIRTH_SEQ_INC, setResult(true, PAYLOADS_DBIRTH_SEQ_INC));
					}
					if (testResults.get(ID_MESSAGE_FLOW_DEVICE_BIRTH_PUBLISH_DBIRTH_PAYLOAD_SEQ) == null) {
						testResults.put(ID_MESSAGE_FLOW_DEVICE_BIRTH_PUBLISH_DBIRTH_PAYLOAD_SEQ,
								setResult(true, MESSAGE_FLOW_DEVICE_BIRTH_PUBLISH_DBIRTH_PAYLOAD_SEQ));
					}
				} else {
					testResults.put(ID_PAYLOADS_DBIRTH_SEQ_INC, setResult(false, PAYLOADS_DBIRTH_SEQ_INC));
					testResults.put(ID_MESSAGE_FLOW_DEVICE_BIRTH_PUBLISH_DBIRTH_PAYLOAD_SEQ,
							setResult(false, MESSAGE_FLOW_DEVICE_BIRTH_PUBLISH_DBIRTH_PAYLOAD_SEQ));
				}
			}
			edgeSeqs.put(id, payload.getHeader().getSeq());
		} else {
			testResults.put(ID_PAYLOADS_DBIRTH_SEQ_INC, setResult(false, PAYLOADS_DBIRTH_SEQ_INC));
			testResults.put(ID_MESSAGE_FLOW_DEVICE_BIRTH_PUBLISH_DBIRTH_PAYLOAD_SEQ,
					setResult(false, MESSAGE_FLOW_DEVICE_BIRTH_PUBLISH_DBIRTH_PAYLOAD_SEQ));
		}

		if (payload != null) {
			String id = edgeNodeDescriptor + "/" + device_id;
			deviceBirthMetrics.put(id, payload.getContent().getMetricsList());
			deviceLastMetrics.put(id, payload.getContent().getMetricsList());

			long lastHistoricalTimestamp = 0L;
			List<Metric> metrics = payload.getContent().getMetricsList();
			ListIterator<Metric> metricIterator = metrics.listIterator();
			boolean aliasMapInitialized = false;
			while (metricIterator.hasNext()) {
				Metric current = metricIterator.next();

				if (current.hasAlias()) {
					Map<Long, String> aliasMap = edgeAliasMaps.get(id);
					if (!aliasMapInitialized) {
						aliasMap = edgeAliasMaps.computeIfAbsent(id, (k) -> new HashMap<>());
						aliasMap.clear();
						aliasMapInitialized = true;
					}

					logger.debug("Creating alias: {} -> {}", current.getAlias(), current.getName());
					aliasMap.put(current.getAlias(), current.getName());
				}

				if (!isHistoricalPayload) {
					if (!setResultIfNotFail(testResults, current.getTimestamp() >= lastHistoricalTimestamp,
							ID_OPERATIONAL_BEHAVIOR_DATA_PUBLISH_DBIRTH_ORDER,
							OPERATIONAL_BEHAVIOR_DATA_PUBLISH_DBIRTH_ORDER)) {
						log(TEST_FAILED_FOR_ASSERTION + ID_OPERATIONAL_BEHAVIOR_DATA_PUBLISH_DBIRTH_ORDER
								+ ": metric name: " + current.getName());
					}
					lastHistoricalTimestamp = current.getTimestamp();
				}
			}
		}
	}

	@SpecAssertion(
			section = Sections.PAYLOADS_P_DDEATH,
			id = ID_PAYLOADS_DDEATH_SEQ_INC)
	private void handleDDEATH(String topicPrefix, String edgeNodeDescriptor, String device_id,
			PayloadOrBuilder payload) {
		logger.info("Monitor: *** DDEATH *** {}/{}/{}", topicPrefix, edgeNodeDescriptor, device_id);
		if (!edge_to_devices.keySet().contains(edgeNodeDescriptor)) {
			logger.error("Monitor: DDEATH received but no edge node recorded");
		} else {
			HashSet<String> devices = (HashSet<String>) edge_to_devices.get(edgeNodeDescriptor);
			if (!devices.contains(device_id)) {
				logger.error("Monitor: DDEATH before DBIRTH for device {} on edge {}", device_id, edgeNodeDescriptor);
			} else {
				logger.info("Monitor: removing device id {} for edge node id {} on DDEATH", device_id,
						edgeNodeDescriptor);
				devices.remove(device_id);
			}
		}

		if (payload != null && payload.getHeader().hasSeq()) {
			String id = edgeNodeDescriptor;

			if (edgeSeqs.get(id) != null) {
				long expectedSeq = getNextSeq((Long) edgeSeqs.get(id));
				if (payload.getHeader().getSeq() == expectedSeq) {
					if (testResults.get(ID_PAYLOADS_DDEATH_SEQ_INC) == null) {
						testResults.put(ID_PAYLOADS_DDEATH_SEQ_INC, setResult(true, PAYLOADS_DDEATH_SEQ_INC));
					}
				} else {
					testResults.put(ID_PAYLOADS_DDEATH_SEQ_INC, setResult(false, PAYLOADS_DDEATH_SEQ_INC));
				}
			}
			edgeSeqs.put(id, payload.getHeader().getSeq());
		} else {
			testResults.put(ID_PAYLOADS_DDEATH_SEQ_INC, setResult(false, PAYLOADS_DDEATH_SEQ_INC));
		}
	}

	@SpecAssertion(
			section = Sections.PAYLOADS_P_DDATA,
			id = ID_PAYLOADS_DDATA_SEQ_INC)
	@SpecAssertion(
			section = Sections.PAYLOADS_DESC_DBIRTH,
			id = ID_TOPICS_DBIRTH_METRIC_REQS)
	@SpecAssertion(
			section = Sections.PAYLOADS_DESC_NBIRTH,
			id = ID_TOPICS_NMETA_TEMPLATES)
	@SpecAssertion(
			section = Sections.OPERATIONAL_BEHAVIOR_DATA_PUBLISH,
			id = ID_OPERATIONAL_BEHAVIOR_DATA_PUBLISH_DBIRTH)
	@SpecAssertion(
			section = Sections.OPERATIONAL_BEHAVIOR_DATA_PUBLISH,
			id = ID_OPERATIONAL_BEHAVIOR_DATA_PUBLISH_DBIRTH_ORDER)
	@SpecAssertion(
			section = Sections.OPERATIONAL_BEHAVIOR_DATA_PUBLISH,
			id = ID_OPERATIONAL_BEHAVIOR_DATA_PUBLISH_DBIRTH_CHANGE)
	@SpecAssertion(
			section = Sections.PRINCIPLES_REPORT_BY_EXCEPTION,
			id = ID_PRINCIPLES_RBE_RECOMMENDED)
	@SpecAssertion(
			section = Sections.PAYLOADS_P_PAYLOAD,
			id = ID_PAYLOADS_SEQUENCE_NUM_INCREMENTING)
	private void handleDDATA(String topicPrefix, String edgeNodeDescriptor, String device_id,
			PayloadOrBuilder payload) {
		// is_historical moved from Metric to the payload Header in Sparkplug 4.0.0: a payload reports
		// current values or past ones, never a mixture, so the check is made once per message
		final boolean isHistoricalPayload = payload.hasHeader() && payload.getHeader().getIsHistorical();
		logger.info("Monitor: *** DDATA *** {}/{}/{}", topicPrefix, edgeNodeDescriptor, device_id);

		boolean correct_seq = false;
		if (payload.getHeader().hasSeq()) {
			String id = edgeNodeDescriptor;
			if (edgeSeqs.get(id) != null) {
				long expectedSeq = getNextSeq((Long) edgeSeqs.get(id));
				if (payload.getHeader().getSeq() == expectedSeq) {
					correct_seq = true;
				}
			}
			edgeSeqs.put(id, payload.getHeader().getSeq());
		}
		if (ignoreSeqNumCheck) {
			setResultIfNotFail(testResults, true, ID_PAYLOADS_NDATA_SEQ_INC, PAYLOADS_NDATA_SEQ_INC);
			setResultIfNotFail(testResults, true, ID_PAYLOADS_SEQUENCE_NUM_INCREMENTING,
					PAYLOADS_SEQUENCE_NUM_INCREMENTING);
		} else {
			setResultIfNotFail(testResults, correct_seq, ID_PAYLOADS_DDATA_SEQ_INC, PAYLOADS_DDATA_SEQ_INC);
			setResultIfNotFail(testResults, correct_seq, ID_PAYLOADS_SEQUENCE_NUM_INCREMENTING,
					PAYLOADS_SEQUENCE_NUM_INCREMENTING);
		}

		long lastHistoricalTimestamp = 0L;
		List<Metric> metrics = payload.getContent().getMetricsList();
		String id = edgeNodeDescriptor + "/" + device_id;
		ListIterator<Metric> metricIterator = metrics.listIterator();
		while (metricIterator.hasNext()) {
			Metric current = metricIterator.next();

			// Get the metric name if aliases are used and set it as needed
			String currentMetricName = current.getName();
			if (!current.hasName() && current.hasAlias()) {
				currentMetricName = edgeAliasMaps.get(id).get(current.getAlias());
				logger.debug("Got currentMetricName from alias: {} -> {}", current.getAlias(), currentMetricName);
			}

			List<Metric> birthMetrics = deviceBirthMetrics.get(id);
			if (birthMetrics != null) {
				boolean found = false;
				// look for the current metric name in the birth metrics
				for (Metric birth : birthMetrics) {
					if (birth.getName().equals(currentMetricName)) {
						found = true;
						break;
					}
				}

				if (!setResultIfNotFail(testResults, found, ID_TOPICS_DBIRTH_METRIC_REQS, TOPICS_DBIRTH_METRIC_REQS)) {
					log(TEST_FAILED_FOR_ASSERTION + ID_TOPICS_DBIRTH_METRIC_REQS + ": metric name: "
							+ currentMetricName);
				}
				if (!setResultIfNotFail(testResults, found, ID_OPERATIONAL_BEHAVIOR_DATA_PUBLISH_DBIRTH,
						OPERATIONAL_BEHAVIOR_DATA_PUBLISH_DBIRTH)) {
					log(TEST_FAILED_FOR_ASSERTION + ID_OPERATIONAL_BEHAVIOR_DATA_PUBLISH_DBIRTH + ": metric name: "
							+ currentMetricName);
				}
			}

			List<Metric> eBirthMetrics = edgeBirthMetrics.get(id);
			if (eBirthMetrics != null && current.getDatatype() == DataType.Template) {
				if (current.getValue().hasTemplateValue()) {
					Template template = current.getValue().getTemplateValue();
					// instances must have a reference
					if (template.hasTemplateRef()) {
						boolean found = false;
						String templateName = template.getTemplateRef();
						// look for the template in the birth metrics
						for (Metric birth : eBirthMetrics) {
							if (birth.getName().equals(templateName)) {

								if (birth.getValue().hasTemplateValue()) {
									Template templatedef = birth.getValue().getTemplateValue();
									if (templatedef.hasIsDefinition() && templatedef.hasIsDefinition()
											&& !templatedef.hasTemplateRef()) {
										found = true;
										break;
									}
								}

							}
						}
						if (!setResultIfNotFail(testResults, found, ID_TOPICS_NMETA_TEMPLATES,
								TOPICS_NMETA_TEMPLATES)) {
							log(TEST_FAILED_FOR_ASSERTION + ID_TOPICS_NMETA_TEMPLATES + ": metric name: "
									+ currentMetricName);
						}
					}
				}
			}

			if (!isHistoricalPayload) {
				if (!setResultIfNotFail(testResults, current.getTimestamp() >= lastHistoricalTimestamp,
						ID_OPERATIONAL_BEHAVIOR_DATA_PUBLISH_DBIRTH_ORDER,
						OPERATIONAL_BEHAVIOR_DATA_PUBLISH_DBIRTH_ORDER)) {
					log(TEST_FAILED_FOR_ASSERTION + ID_OPERATIONAL_BEHAVIOR_DATA_PUBLISH_DBIRTH_ORDER
							+ ": metric name: " + currentMetricName);
				}
				lastHistoricalTimestamp = current.getTimestamp();
			}

			List<Metric> lastMetrics = deviceLastMetrics.get(id);
			if (lastMetrics != null) {
				boolean found = false;
				// look for the current metric name in the last metrics
				for (Metric last : lastMetrics) {
					// Get the metric name if aliases are used and set it as needed
					String lastMetricName = last.getName();
					if (!last.hasName() && last.hasAlias()) {
						lastMetricName = edgeAliasMaps.get(id).get(last.getAlias());
					}

					if (lastMetricName.equals(currentMetricName)) {
						found = true;
						if (!setShouldResultIfNotFail(testResults, !metricsEqual(current, last),
								ID_OPERATIONAL_BEHAVIOR_DATA_PUBLISH_DBIRTH_CHANGE,
								OPERATIONAL_BEHAVIOR_DATA_PUBLISH_DBIRTH_CHANGE)) {
							log(TEST_FAILED_FOR_ASSERTION + ID_OPERATIONAL_BEHAVIOR_DATA_PUBLISH_DBIRTH_CHANGE
									+ ": metric name: " + currentMetricName);
						}
						if (!setShouldResultIfNotFail(testResults, !metricsEqual(current, last),
								ID_PRINCIPLES_RBE_RECOMMENDED, PRINCIPLES_RBE_RECOMMENDED)) {
							log(TEST_FAILED_FOR_ASSERTION + ID_PRINCIPLES_RBE_RECOMMENDED + ": metric name: "
									+ currentMetricName);
						}
						break;
					}
				}
			}
		}
		deviceLastMetrics.put(id, metrics);
	}

	@SpecAssertion(
			section = Sections.OPERATIONAL_BEHAVIOR_SPARKPLUG_HOST_APPLICATION_SESSION_ESTABLISHMENT,
			id = ID_OPERATIONAL_BEHAVIOR_HOST_APPLICATION_HOST_ID)
	private void handleSTATE(String clientId, SparkplugTopic topic, String payload) {
		if (ignoreDupHostCheck) {
			return;
		}

		String hostid = topic.getHostApplicationId();
		if (hostid == null || hostid.isEmpty()) {
			return;
		}
		logger.info("Monitor: clientid {} *** STATE *** {} {}", clientId, hostid, payload);

		ObjectMapper mapper = new ObjectMapper();
		boolean isValidPayload = true;

		JsonNode json = null;
		try {
			json = mapper.readTree(payload);
		} catch (Exception e) {
			isValidPayload = false;
		}

		if (isValidPayload && json != null) {
			if (json.has("online")) {
				JsonNode online = json.get("online");
				if (online.isBoolean()) {
					boolean check = true;
					boolean state = online.booleanValue();
					String hostClientid = hostClientids.get(hostid);
					if (state) {
						if (hostClientid != null) {
							if (hostClientid.equals(clientId)) {
								check = false; // two different clientids with the same hostid online
							}
						}
						hostClientids.put(hostid, clientId);
					} else {
						if (hostClientid != null) {
							hostClientids.remove(hostid);
						} else {
							// didn't find host online but it might not be an error
						}
					}
					setShouldResultIfNotFail(testResults, check, ID_OPERATIONAL_BEHAVIOR_HOST_APPLICATION_HOST_ID,
							OPERATIONAL_BEHAVIOR_HOST_APPLICATION_HOST_ID);
				}
			}
		}
	}

	private boolean metricsEqual(Metric metricOne, Metric metricTwo) {
		/*
		 * We don't use the metric equals methods because it includes a timestamp check too.
		 * We should consider metrics equal even if the timestamp has been updated.
		 * - Wes Johnson
		 */
		if (metricOne == null && metricTwo == null) {
			logger.debug("metricOne and metricTwo are null");
			return true;
		} else if (metricOne != null && metricTwo == null) {
			logger.debug("metricOne is not null and metricTwo is null");
			return false;
		} else if (metricOne == null && metricTwo != null) {
			logger.debug("metricOne is null and metricTwo is not null");
			return false;
		} else {
			logger.debug("metricOne and metricTwo are not null");
			if (metricOne.getAlias() == metricTwo.getAlias() && metricOne.getName() == metricTwo.getName()
					&& metricOne.getValue().getBooleanValue() == metricTwo.getValue().getBooleanValue()
					&& metricOne.getValue().getBytesValue() == metricTwo.getValue().getBytesValue()
					&& metricOne.getValue().getDatasetValue() == metricTwo.getValue().getDatasetValue()
					&& metricOne.getValue().getDoubleValue() == metricTwo.getValue().getDoubleValue()
					&& metricOne.getValue().getFloatValue() == metricTwo.getValue().getFloatValue()
					&& Utils.getIntValue(metricOne) == Utils.getIntValue(metricTwo)
					&& Utils.getLongValue(metricOne) == Utils.getLongValue(metricTwo)
					&& metricOne.getValue().getStringValue() == metricTwo.getValue().getStringValue()
					&& metricOne.getValue().getTemplateValue() == metricTwo.getValue().getTemplateValue()) {
				// Metrics are considered equal if the name, alias, and values are equal
				logger.trace("Metrics match...");
				return true;
			} else {
				logger.trace("Metrics don't match...");
				return false;
			}
		}
	}
}
