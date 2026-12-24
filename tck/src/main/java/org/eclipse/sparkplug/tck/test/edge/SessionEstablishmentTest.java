/*******************************************************************************
 * Copyright (c) 2021, 2024 Ian Craggs
 *
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v2.0
 * which is available at https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *    Ian Craggs - initial implementation and documentation
 *    Anja Helmbrecht-Schaar
 *******************************************************************************/

package org.eclipse.sparkplug.tck.test.edge;

import static org.eclipse.sparkplug.tck.test.common.Constants.FAIL;
import static org.eclipse.sparkplug.tck.test.common.Constants.NOT_EXECUTED;
import static org.eclipse.sparkplug.tck.test.common.Constants.PASS;
import static org.eclipse.sparkplug.tck.test.common.Constants.TOPIC_PATH_DBIRTH;
import static org.eclipse.sparkplug.tck.test.common.Constants.TOPIC_PATH_DCMD;
import static org.eclipse.sparkplug.tck.test.common.Constants.TOPIC_PATH_DDATA;
import static org.eclipse.sparkplug.tck.test.common.Constants.TOPIC_PATH_NBIRTH;
import static org.eclipse.sparkplug.tck.test.common.Constants.TOPIC_PATH_NCMD;
import static org.eclipse.sparkplug.tck.test.common.Constants.TOPIC_PATH_NDATA;
import static org.eclipse.sparkplug.tck.test.common.Constants.TOPIC_PATH_NDEATH;
import static org.eclipse.sparkplug.tck.test.common.Constants.TOPIC_PATH_STATE;
import static org.eclipse.sparkplug.tck.test.common.Constants.TOPIC_ROOT_SP_PV_4_0;
import static org.eclipse.sparkplug.tck.test.common.Requirements.*;
import static org.eclipse.sparkplug.tck.test.common.Utils.setResult;
import static org.eclipse.sparkplug.tck.test.common.Utils.setShouldResultIfNotFail;

import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.sparkplug.tck.sparkplug.Sections;
import org.eclipse.sparkplug.tck.test.Results;
import org.eclipse.sparkplug.tck.test.TCK;
import org.eclipse.sparkplug.tck.test.TCK.Utilities;
import org.eclipse.sparkplug.tck.test.TCKTest;
import org.eclipse.sparkplug.tck.test.common.Constants;
import org.eclipse.tahu.protobuf.SparkplugBProto.Payload.Metric;
import org.eclipse.tahu.protobuf.SparkplugBProto.PayloadOrBuilder;
import org.eclipse.sparkplug.tck.test.common.Utils;
import org.jboss.test.audit.annotations.SpecAssertion;
import org.jboss.test.audit.annotations.SpecVersion;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.hivemq.extension.sdk.api.annotations.NotNull;
import com.hivemq.extension.sdk.api.packets.connect.ConnectPacket;
import com.hivemq.extension.sdk.api.packets.connect.WillPublishPacket;
import com.hivemq.extension.sdk.api.packets.disconnect.DisconnectPacket;
import com.hivemq.extension.sdk.api.packets.general.MqttVersion;
import com.hivemq.extension.sdk.api.packets.publish.PublishPacket;
import com.hivemq.extension.sdk.api.packets.subscribe.SubscribePacket;
import com.hivemq.extension.sdk.api.packets.subscribe.Subscription;
import com.hivemq.extension.sdk.api.services.Services;
import com.hivemq.extension.sdk.api.services.publish.PublishService;
import org.eclipse.sparkplug.tck.test.common.SparkplugTopic;

/**
 * This is the edge node Sparkplug session establishment.
 *
 * @author Ian Craggs
 * @author Mitchell McPartland
 */
@SpecVersion(
		spec = "sparkplug",
		version = "4.0.0-SNAPSHOT")
public class SessionEstablishmentTest extends TCKTest {
	private static final @NotNull Logger logger = LoggerFactory.getLogger("Sparkplug");

	public static final @NotNull List<String> testIds = List.of(ID_PRINCIPLES_BIRTH_CERTIFICATES_ORDER,
			ID_PRINCIPLES_PERSISTENCE_CLEAN_SESSION_311, ID_PRINCIPLES_PERSISTENCE_CLEAN_SESSION_50,
			ID_PAYLOADS_NDEATH_WILL_MESSAGE_QOS, ID_PAYLOADS_NDEATH_SEQ, ID_TOPICS_NDEATH_SEQ, ID_TOPICS_NDEATH_PAYLOAD,
			ID_PAYLOADS_NDEATH_WILL_MESSAGE_RETAIN, ID_PAYLOADS_NDEATH_WILL_MESSAGE, ID_PAYLOADS_NBIRTH_QOS,
			ID_PAYLOADS_NBIRTH_RETAIN, ID_PAYLOADS_NBIRTH_SEQ, ID_PAYLOADS_SEQUENCE_NUM_REQ_NBIRTH,
			ID_PAYLOADS_NBIRTH_BDSEQ, ID_PAYLOADS_NBIRTH_TIMESTAMP, ID_PAYLOADS_NBIRTH_REBIRTH_REQ,
			ID_PAYLOADS_NDEATH_BDSEQ, ID_MESSAGE_FLOW_EDGE_NODE_NCMD_SUBSCRIBE, ID_TOPICS_NBIRTH_MQTT,
			ID_TOPICS_NBIRTH_SEQ_NUM, ID_TOPICS_NBIRTH_TIMESTAMP_1, ID_TOPICS_NBIRTH_BDSEQ_INCLUDED,
			ID_TOPICS_NBIRTH_BDSEQ_MATCHING, ID_PAYLOADS_DBIRTH_QOS, ID_PAYLOADS_DBIRTH_RETAIN, ID_TOPICS_DBIRTH_MQTT,
			ID_TOPICS_DBIRTH_TIMESTAMP_1, ID_PAYLOADS_DBIRTH_TIMESTAMP, ID_PAYLOADS_DBIRTH_SEQ, ID_TOPICS_DBIRTH_SEQ,
			ID_PAYLOADS_DBIRTH_SEQ_INC, ID_PAYLOADS_DBIRTH_ORDER, ID_OPERATIONAL_BEHAVIOR_DATA_PUBLISH_NBIRTH_VALUES,
			ID_OPERATIONAL_BEHAVIOR_DATA_PUBLISH_DBIRTH_VALUES, ID_TOPICS_NBIRTH_METRICS, ID_TOPICS_DBIRTH_METRICS,
			ID_MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_NBIRTH_QOS, ID_MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_NBIRTH_RETAINED,
			ID_MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_NBIRTH_PAYLOAD_SEQ,
			ID_MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_NBIRTH_PAYLOAD,
			ID_MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_WILL_MESSAGE_WILL_RETAINED,
			ID_MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_WILL_MESSAGE_PAYLOAD,
			ID_MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_WILL_MESSAGE,
			ID_MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_WILL_MESSAGE_TOPIC, ID_MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_CONNECT,
			ID_MESSAGE_FLOW_EDGE_NODE_NCMD_SUBSCRIBE, ID_MESSAGE_FLOW_DEVICE_DCMD_SUBSCRIBE,
			ID_MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_NBIRTH_TOPIC, ID_MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_PHID_WAIT,
			ID_MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_WILL_MESSAGE_QOS,
			ID_MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_NBIRTH_PAYLOAD_BDSEQ,
			ID_MESSAGE_FLOW_DEVICE_BIRTH_PUBLISH_DBIRTH_TOPIC, ID_MESSAGE_FLOW_DEVICE_BIRTH_PUBLISH_DBIRTH_PAYLOAD,
			ID_MESSAGE_FLOW_DEVICE_BIRTH_PUBLISH_DBIRTH_QOS, ID_MESSAGE_FLOW_DEVICE_BIRTH_PUBLISH_DBIRTH_RETAINED,
			ID_MESSAGE_FLOW_DEVICE_BIRTH_PUBLISH_NBIRTH_WAIT,
			ID_MESSAGE_FLOW_DEVICE_BIRTH_PUBLISH_DBIRTH_MATCH_EDGE_NODE_TOPIC, ID_PAYLOADS_NBIRTH_BDSEQ_REPEAT,
			ID_PAYLOADS_NDATA_ORDER, ID_PAYLOADS_DDATA_ORDER, ID_PAYLOADS_ALIAS_UNIQUENESS, ID_TOPICS_NBIRTH_TOPIC,
			ID_TOPICS_DBIRTH_TOPIC, ID_CASE_SENSITIVITY_METRIC_NAMES, ID_PAYLOADS_TIMESTAMP_BIRTH_DATA_REQUIREMENT,
			ID_PAYLOADS_ALIAS_ASSIGNED, ID_TOPICS_NBIRTH_NO_METADATA, ID_TOPICS_DBIRTH_NO_METADATA);

	private final @NotNull TCK theTCK;
	private @NotNull Utilities utilities = null;
	private final @NotNull Map<String, Boolean> deviceIds = new HashMap<>();

	private @NotNull String testClientId = null;
	private @NotNull String hostApplicationId;
	private @NotNull String topicPrefix;
	private @NotNull String edgeNodeId;
	private @NotNull boolean ncmdFound = false;
	private @NotNull boolean dcmdFound = false;
	private @NotNull boolean stateFound = false;
	private @NotNull boolean ndataFound = false;
	private @NotNull boolean ddataFound = false;
	private @NotNull boolean nbirthFound = false;
	private @NotNull boolean nbirthTopic = false;
	private @NotNull long seq = -1;
	private @NotNull long deathBdSeq = -1;
	private @NotNull long birthBdSeq = -1;
	private @NotNull HashSet<Long> aliases = new HashSet<Long>();

	// Host Application variables
	private boolean hostCreated = false;

	private PublishService publishService = Services.publishService();

	public SessionEstablishmentTest(TCK aTCK, Utilities utilities, String[] parms, Results.Config config) {
		logger.info("Edge Node session establishment test. Parameters: {} ", Arrays.asList(parms));
		theTCK = aTCK;
		this.utilities = utilities;

		if (parms.length < 3) {
			log("Not enough parameters: " + Arrays.toString(parms));
			log("Parameters to edge session establishment test must be: hostApplicationId topicPrefix"
					+ " edgeNodeId [deviceIds]");
			throw new IllegalArgumentException();
		}

		hostApplicationId = parms[0];
		topicPrefix = parms[1];
		edgeNodeId = parms[2];

		// Initialize DeviceIds - Param: 0=host_application_id 1=topic_prefix 2=edge_node_id 3=[device_ids]
		if (parms.length > 3) {
			for (int i = 3; i < parms.length; i++) {
				logger.debug("Add to deviceIds device: {} ", parms[i]);
				deviceIds.put(parms[i], false);
			}
		} else {
			// no devices
			testResults.put(ID_PAYLOADS_DBIRTH_QOS, NOT_EXECUTED);
			testResults.put(ID_PAYLOADS_DBIRTH_RETAIN, NOT_EXECUTED);
			testResults.put(ID_PAYLOADS_DBIRTH_TIMESTAMP, NOT_EXECUTED);
			testResults.put(ID_PAYLOADS_DBIRTH_SEQ, NOT_EXECUTED);
			testResults.put(ID_TOPICS_DBIRTH_MQTT, NOT_EXECUTED);
			testResults.put(ID_TOPICS_DBIRTH_TIMESTAMP_1, NOT_EXECUTED);
		}
		logger.info("Host application id: {}, Group id: {}, Edge node id: {}, Device ids: {}", hostApplicationId,
				topicPrefix, edgeNodeId, deviceIds.keySet());

		if (Utils.checkHostApplicationIsOnline(hostApplicationId).get()) {
			logger.info("Host Application is online, so using that");
		} else {
			logger.info("Creating host application");
			try {
				utilities.getHostApps().hostOnline(hostApplicationId, true);
			} catch (MqttException m) {
				throw new IllegalStateException();
			}
			hostCreated = true;
		}
	}

	public String getName() {
		return "Edge SessionEstablishment";
	}

	public String[] getTestIds() {
		return testIds.toArray(new String[0]);
	}

	public Map<String, String> getResults() {
		return testResults;
	}

	@Override
	public void endTest(Map<String, String> results) {
		testResults.putAll(results);
		if (hostCreated) {
			try {
				utilities.getHostApps().hostOffline();
			} catch (MqttException m) {
				logger.error("endTest", m);
			}
		}
		testClientId = null;
		nbirthFound = false;
		nbirthTopic = false;
		deathBdSeq = -1;
		Utils.setEndTest(getName(), testIds, testResults);
		reportResults(testResults);
	}

	@SpecAssertion(
			section = Sections.PRINCIPLES_PERSISTENT_VS_NON_PERSISTENT_CONNECTIONS,
			id = ID_PRINCIPLES_PERSISTENCE_CLEAN_SESSION_311)
	@SpecAssertion(
			section = Sections.PRINCIPLES_PERSISTENT_VS_NON_PERSISTENT_CONNECTIONS,
			id = ID_PRINCIPLES_PERSISTENCE_CLEAN_SESSION_50)
	@SpecAssertion(
			section = Sections.PAYLOADS_P_NDEATH,
			id = ID_PAYLOADS_NDEATH_WILL_MESSAGE)

	@SpecAssertion(
			section = Sections.OPERATIONAL_BEHAVIOR_EDGE_NODE_SESSION_ESTABLISHMENT,
			id = ID_MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_CONNECT)
	@SpecAssertion(
			section = Sections.OPERATIONAL_BEHAVIOR_EDGE_NODE_SESSION_ESTABLISHMENT,
			id = ID_MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_WILL_MESSAGE)
	@SpecAssertion(
			section = Sections.OPERATIONAL_BEHAVIOR_EDGE_NODE_SESSION_ESTABLISHMENT,
			id = ID_MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_WILL_MESSAGE_TOPIC)
	public void connect(final @NotNull String clientId, final @NotNull ConnectPacket packet) {
		logger.info("Edge session establishment test - connect");

		/* Determine if this the connect packet for the Edge node under test.
		 * Set the clientid if so. */
		Optional<WillPublishPacket> willPublishPacketOptional = packet.getWillPublish();
		if (willPublishPacketOptional.isPresent()) {
			WillPublishPacket willPublishPacket = willPublishPacketOptional.get();
			String willTopic = willPublishPacket.getTopic();
			if (willTopic.equals(SparkplugTopic.nodeTopic(topicPrefix, TOPIC_ROOT_SP_PV_4_0, TOPIC_PATH_NDEATH,
					edgeNodeId))) {
				testClientId = clientId;
				logger.info("Edge session establishment test - connect - client id is " + clientId);
				testResults.put(ID_MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_WILL_MESSAGE_TOPIC,
						setResult(true, MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_WILL_MESSAGE_TOPIC));
			} else {
				testResults.put(ID_MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_WILL_MESSAGE_TOPIC,
						setResult(false, MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_WILL_MESSAGE_TOPIC));
			}
		} else {
			testResults.put(ID_MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_WILL_MESSAGE_TOPIC,
					setResult(false, MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_WILL_MESSAGE_TOPIC));
		}

		testResults.put(ID_MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_CONNECT,
				setResult(testClientId != null, MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_CONNECT));

		if (testClientId != null) {

			if (packet.getMqttVersion() == MqttVersion.V_5) {
				logger.debug("Check Req: Clean start = true, session expiry interval = 0.");
				testResults.put(ID_PRINCIPLES_PERSISTENCE_CLEAN_SESSION_50,
						setResult(packet.getCleanStart() && (packet.getSessionExpiryInterval() == 0),
								PRINCIPLES_PERSISTENCE_CLEAN_SESSION_50));
			} else {
				logger.debug("Check Req: Clean session should be set to true.");
				testResults.put(ID_PRINCIPLES_PERSISTENCE_CLEAN_SESSION_311,
						setResult(packet.getCleanStart(), PRINCIPLES_PERSISTENCE_CLEAN_SESSION_311));
			}

			try {
				willPublishPacketOptional = checkWillMessage(packet);
				logger.debug("Check Req: NDEATH not registered as Will in connect packet");
				testResults.put(ID_PAYLOADS_NDEATH_WILL_MESSAGE,
						setResult(willPublishPacketOptional.isPresent(), PAYLOADS_NDEATH_WILL_MESSAGE));

				testResults.put(ID_MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_WILL_MESSAGE, setResult(
						willPublishPacketOptional.isPresent(), MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_WILL_MESSAGE));
			} catch (Exception e) {
				logger.error("Exception in Edge session establishment test: ", e);
			}
		}
	}

	@Override
	public void disconnect(String clientId, DisconnectPacket packet) {

	}

	public void subscribe(final @NotNull String clientId, final @NotNull SubscribePacket packet) {
		logger.info("Edge session establishment test - subscribe");

		if (testClientId == null || !testClientId.equals(clientId)) {
			return; // ignore subscriptions from any other client
		}

		// Example: [topic_prefix/]spPv4.0/DBIRTH/Edge1/Device1
		List<Subscription> subscriptions = packet.getSubscriptions();
		for (Subscription s : subscriptions) {
			SparkplugTopic subscribedTopic = SparkplugTopic.parse(s.getTopicFilter());

			// STATE is never prefixed (tck-id-topics-state-single-namespace).
			if (TOPIC_ROOT_SP_PV_4_0.equals(subscribedTopic.getNamespace()) && subscribedTopic.isState()
					&& subscribedTopic.isWellFormed()
					&& hostApplicationId.equals(subscribedTopic.getHostApplicationId())) {
				stateFound = true;
			} else if (testClientId != null && testClientId.equals(clientId)) {
				if (TOPIC_ROOT_SP_PV_4_0.equals(subscribedTopic.getNamespace())
						&& topicPrefix.equals(subscribedTopic.getTopicPrefix())
						&& edgeNodeId.equals(subscribedTopic.getEdgeNodeId())) {
					if (TOPIC_PATH_NCMD.equals(subscribedTopic.getMessageType())) {
						ncmdFound = true;
					}
					if (TOPIC_PATH_DCMD.equals(subscribedTopic.getMessageType())) {
						dcmdFound = true;
					}
				}
			}
		}
	}

	@SpecAssertion(
			section = Sections.PRINCIPLES_BIRTH_AND_DEATH_CERTIFICATES,
			id = ID_PRINCIPLES_BIRTH_CERTIFICATES_ORDER)
	@SpecAssertion(
			section = Sections.PAYLOADS_P_NDATA,
			id = ID_PAYLOADS_NDATA_ORDER)
	@SpecAssertion(
			section = Sections.PAYLOADS_P_DDATA,
			id = ID_PAYLOADS_DDATA_ORDER)

	public void publish(final @NotNull String clientId, final @NotNull PublishPacket packet) {
		if (testClientId != null && testClientId.equals(clientId)) {
			logger.info("Edge session establishment test - publish -  to topic: {} ", packet.getTopic());
			String topic = packet.getTopic();
			SparkplugTopic sparkplugTopic = SparkplugTopic.parse(topic);

			if (!(TOPIC_ROOT_SP_PV_4_0.equals(sparkplugTopic.getNamespace())
					&& topicPrefix.equals(sparkplugTopic.getTopicPrefix()))) {
				logger.info("Skip - Edge session establishment test for this topic");
				return;
			}

			// Example: [topic_prefix/]spPv4.0/DBIRTH/Edge0/Device0
			if (TOPIC_PATH_NBIRTH.equals(sparkplugTopic.getMessageType())) {
				if (edgeNodeId.equals(sparkplugTopic.getEdgeNodeId())) {
					checkNBirth(packet);
					logger.debug("Check Req: Birth certificates must be first");
					boolean bValid = !(ndataFound || ddataFound);
					testResults.put(ID_PRINCIPLES_BIRTH_CERTIFICATES_ORDER,
							setResult(bValid, PRINCIPLES_BIRTH_CERTIFICATES_ORDER));

					testResults.put(ID_PAYLOADS_NDATA_ORDER, setResult(!ndataFound, PAYLOADS_NDATA_ORDER));

					testResults.put(ID_PAYLOADS_DDATA_ORDER, setResult(!ddataFound, PAYLOADS_DDATA_ORDER));

					nbirthFound = true;
				}
			}
			if (TOPIC_PATH_DBIRTH.equals(sparkplugTopic.getMessageType())
					&& edgeNodeId.equals(sparkplugTopic.getEdgeNodeId())) {
				String device = sparkplugTopic.getDeviceId();
				logger.debug("Start check for Device {} ", device);
				deviceIds.put(device, true);
				checkDBirth(packet);
			} else if (TOPIC_PATH_NDATA.equals(sparkplugTopic.getMessageType())) {
				ndataFound = true;
			} else if (TOPIC_PATH_DDATA.equals(sparkplugTopic.getMessageType())) {
				ddataFound = true;
			}

			if (deviceIds.size() == 0) {
				checkSubscribeTopics();
				theTCK.endTest();
			}
		}
	}

	@SpecAssertion(
			section = Sections.PAYLOADS_P_METRIC,
			id = ID_PAYLOADS_TIMESTAMP_BIRTH_DATA_REQUIREMENT)
	public void checkPayloadsNameInDataRequirement(final @NotNull PayloadOrBuilder sparkplugPayload) {
		logger.debug(
				"Check Req: The timestamp MUST be included with every metric in all NBIRTH, DBIRTH, NDATA, and DDATA messages.");

		boolean isValid = true;
		List<Metric> metrics = sparkplugPayload.getContent().getMetricsList();
		ListIterator<Metric> metricIterator = metrics.listIterator();
		while (metricIterator.hasNext()) {
			Metric current = metricIterator.next();
			if (!current.hasTimestamp()) {
				isValid = false;
				break;
			}
		}
		testResults.put(ID_PAYLOADS_TIMESTAMP_BIRTH_DATA_REQUIREMENT,
				setResult(isValid, PAYLOADS_TIMESTAMP_BIRTH_DATA_REQUIREMENT));
	}

	@SpecAssertion(
			section = Sections.PAYLOADS_P_METRIC,
			id = ID_PAYLOADS_ALIAS_ASSIGNED)
	@SpecAssertion(
			section = Sections.PAYLOADS_P_METRIC,
			id = ID_PAYLOADS_ALIAS_UNIQUENESS)
	public void checkPayloadsAliasAndNameRequirement(final @NotNull PayloadOrBuilder sparkplugPayload) {
		logger.debug("Check Req: "
				+ "a metric is identified by its alias if the META assigned one, otherwise by its name.");

		boolean isValid = true;
		List<Metric> metrics = sparkplugPayload.getContent().getMetricsList();
		ListIterator<Metric> metricIterator = metrics.listIterator();
		while (metricIterator.hasNext()) {
			Metric current = metricIterator.next();
			// Exactly one identifier: the alias when the META assigned one, otherwise the name.
			// Carrying both, or neither, identifies the metric ambiguously.
			if (current.hasAlias() == current.hasName()) {
				isValid = false;
				break;
			}
			if (current.hasAlias()) {
				Long alias = current.getAlias();
				testResults.put(ID_PAYLOADS_ALIAS_UNIQUENESS,
						setResult(!aliases.contains(alias), PAYLOADS_ALIAS_UNIQUENESS));
				aliases.add(alias);
			}
		}
		testResults.put(ID_PAYLOADS_ALIAS_ASSIGNED, setResult(isValid, PAYLOADS_ALIAS_ASSIGNED));
	}

	@SpecAssertion(
			section = Sections.PAYLOADS_P_NDEATH,
			id = ID_PAYLOADS_NDEATH_WILL_MESSAGE_QOS)
	@SpecAssertion(
			section = Sections.PAYLOADS_P_NDEATH,
			id = ID_PAYLOADS_NDEATH_SEQ)
	@SpecAssertion(
			section = Sections.PAYLOADS_DESC_NDEATH,
			id = ID_TOPICS_NDEATH_SEQ)
	@SpecAssertion(
			section = Sections.PAYLOADS_P_NDEATH,
			id = ID_PAYLOADS_NDEATH_WILL_MESSAGE_RETAIN)
	@SpecAssertion(
			section = Sections.PAYLOADS_DESC_NDEATH,
			id = ID_TOPICS_NDEATH_PAYLOAD)

	@SpecAssertion(
			section = Sections.OPERATIONAL_BEHAVIOR_EDGE_NODE_SESSION_ESTABLISHMENT,
			id = ID_MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_WILL_MESSAGE_WILL_RETAINED)
	@SpecAssertion(
			section = Sections.OPERATIONAL_BEHAVIOR_EDGE_NODE_SESSION_ESTABLISHMENT,
			id = ID_MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_WILL_MESSAGE_PAYLOAD)
	@SpecAssertion(
			section = Sections.OPERATIONAL_BEHAVIOR_EDGE_NODE_SESSION_ESTABLISHMENT,
			id = ID_MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_WILL_MESSAGE_QOS)
	public Optional<WillPublishPacket> checkWillMessage(final @NotNull ConnectPacket packet) {
		final Optional<WillPublishPacket> willPublishPacketOptional = packet.getWillPublish();
		if (willPublishPacketOptional.isPresent()) {

			logger.debug("Check Req: NDEATH message must set MQTT Will QoS to 1");
			WillPublishPacket willPublishPacket = willPublishPacketOptional.get();
			boolean bValid = (willPublishPacket.getQos().getQosNumber() == 1);
			testResults.put(ID_PAYLOADS_NDEATH_WILL_MESSAGE_QOS, setResult(bValid, PAYLOADS_NDEATH_WILL_MESSAGE_QOS));
			testResults.put(ID_MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_WILL_MESSAGE_QOS,
					setResult((willPublishPacket.getQos().getQosNumber() == 1),
							MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_WILL_MESSAGE_QOS));

			PayloadOrBuilder sparkplugPayload = Utils.getSparkplugPayload(willPublishPacket);

			testResults.put(ID_MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_WILL_MESSAGE_PAYLOAD,
					setResult(sparkplugPayload != null, MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_WILL_MESSAGE_PAYLOAD));

			if (sparkplugPayload != null && sparkplugPayload.getContent().getMetricsList() != null) {
				List<Metric> metrics = sparkplugPayload.getContent().getMetricsList();
				for (Metric m : metrics) {
					if (m.getName().equals("bdSeq") && Utils.hasLongValue(m)) {
						deathBdSeq = Utils.getLongValue(m);
						break;
					}
				}
				logger.debug("Check Req: NDEATH payload must only include a single metric, the bdSeq number");
				bValid = (deathBdSeq != -1 && metrics.size() == 1);
				testResults.put(ID_TOPICS_NDEATH_PAYLOAD, setResult(bValid, TOPICS_NDEATH_PAYLOAD));

				logger.debug("Check Req: NDEATH must not include a sequence number");
				bValid = !sparkplugPayload.getHeader().hasSeq();
				testResults.put(ID_PAYLOADS_NDEATH_SEQ, setResult(bValid, PAYLOADS_NDEATH_SEQ));
				testResults.put(ID_TOPICS_NDEATH_SEQ, setResult(bValid, TOPICS_NDEATH_SEQ));
				testResults.put(ID_TOPICS_NDEATH_PAYLOAD, setResult(bValid, TOPICS_NDEATH_PAYLOAD));

				logger.debug("Check Req: NDEATH retained flag must be false");
				bValid = !willPublishPacket.getRetain();
				testResults.put(ID_PAYLOADS_NDEATH_WILL_MESSAGE_RETAIN,
						setResult(bValid, PAYLOADS_NDEATH_WILL_MESSAGE_RETAIN));

				testResults.put(ID_MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_WILL_MESSAGE_WILL_RETAINED,
						setResult(bValid, MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_WILL_MESSAGE_WILL_RETAINED));
			}
		}
		return willPublishPacketOptional;
	}

	@SpecAssertion(
			section = Sections.PAYLOADS_DESC_NBIRTH,
			id = ID_TOPICS_NBIRTH_MQTT)
	@SpecAssertion(
			section = Sections.PAYLOADS_DESC_NBIRTH,
			id = ID_TOPICS_NBIRTH_SEQ_NUM)
	@SpecAssertion(
			section = Sections.PAYLOADS_DESC_NBIRTH,
			id = ID_TOPICS_NBIRTH_TIMESTAMP_1)
	@SpecAssertion(
			section = Sections.PAYLOADS_DESC_NBIRTH,
			id = ID_TOPICS_NBIRTH_BDSEQ_INCLUDED)
	@SpecAssertion(
			section = Sections.PAYLOADS_DESC_NBIRTH,
			id = ID_TOPICS_NBIRTH_BDSEQ_MATCHING)
	@SpecAssertion(
			section = Sections.PAYLOADS_DESC_NBIRTH,
			id = ID_TOPICS_NBIRTH_METRICS)

	@SpecAssertion(
			section = Sections.PAYLOADS_P_NBIRTH,
			id = ID_PAYLOADS_NBIRTH_BDSEQ)
	@SpecAssertion(
			section = Sections.PAYLOADS_P_NBIRTH,
			id = ID_PAYLOADS_NBIRTH_QOS)
	@SpecAssertion(
			section = Sections.PAYLOADS_P_NBIRTH,
			id = ID_PAYLOADS_NBIRTH_RETAIN)
	@SpecAssertion(
			section = Sections.PAYLOADS_P_NBIRTH,
			id = ID_PAYLOADS_NBIRTH_SEQ)
	@SpecAssertion(
			section = Sections.PAYLOADS_P_PAYLOAD,
			id = ID_PAYLOADS_SEQUENCE_NUM_REQ_NBIRTH)
	@SpecAssertion(
			section = Sections.PAYLOADS_P_NBIRTH,
			id = ID_PAYLOADS_NBIRTH_TIMESTAMP)
	@SpecAssertion(
			section = Sections.PAYLOADS_P_NBIRTH,
			id = ID_PAYLOADS_NBIRTH_REBIRTH_REQ)
	@SpecAssertion(
			section = Sections.PAYLOADS_P_NDEATH,
			id = ID_PAYLOADS_NDEATH_BDSEQ)
	@SpecAssertion(
			section = Sections.PAYLOADS_DESC_NBIRTH,
			id = ID_TOPICS_NBIRTH_NO_METADATA)
	@SpecAssertion(
			section = Sections.OPERATIONAL_BEHAVIOR_DATA_PUBLISH,
			id = ID_OPERATIONAL_BEHAVIOR_DATA_PUBLISH_NBIRTH_VALUES)

	@SpecAssertion(
			section = Sections.OPERATIONAL_BEHAVIOR_EDGE_NODE_SESSION_ESTABLISHMENT,
			id = ID_MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_NBIRTH_QOS)
	@SpecAssertion(
			section = Sections.OPERATIONAL_BEHAVIOR_EDGE_NODE_SESSION_ESTABLISHMENT,
			id = ID_MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_NBIRTH_RETAINED)
	@SpecAssertion(
			section = Sections.OPERATIONAL_BEHAVIOR_EDGE_NODE_SESSION_ESTABLISHMENT,
			id = ID_MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_NBIRTH_TOPIC)
	@SpecAssertion(
			section = Sections.OPERATIONAL_BEHAVIOR_EDGE_NODE_SESSION_ESTABLISHMENT,
			id = ID_MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_NBIRTH_PAYLOAD_SEQ)
	@SpecAssertion(
			section = Sections.OPERATIONAL_BEHAVIOR_EDGE_NODE_SESSION_ESTABLISHMENT,
			id = ID_MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_NBIRTH_PAYLOAD)
	@SpecAssertion(
			section = Sections.OPERATIONAL_BEHAVIOR_EDGE_NODE_SESSION_ESTABLISHMENT,
			id = ID_MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_PHID_WAIT)
	@SpecAssertion(
			section = Sections.OPERATIONAL_BEHAVIOR_EDGE_NODE_SESSION_ESTABLISHMENT,
			id = ID_MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_NBIRTH_PAYLOAD_BDSEQ)
	@SpecAssertion(
			section = Sections.PAYLOADS_P_NBIRTH,
			id = ID_PAYLOADS_NBIRTH_BDSEQ_REPEAT)
	@SpecAssertion(
			section = Sections.TOPICS_BIRTH_MESSAGE_NBIRTH,
			id = ID_TOPICS_NBIRTH_TOPIC)
	@SpecAssertion(
			section = Sections.OPERATIONAL_BEHAVIOR_CASE_SENSITIVITY,
			id = ID_CASE_SENSITIVITY_METRIC_NAMES)
	public void checkNBirth(final @NotNull PublishPacket packet) {
		Date receivedBirth = new Date();
		long millisReceivedBirth = receivedBirth.getTime();
		long millisPastFiveMin = millisReceivedBirth - (5 * 60 * 1000);

		testResults.put(ID_MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_PHID_WAIT,
				setResult(stateFound, MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_PHID_WAIT));

		logger.debug("Check Req: NBIRTH message must have Qos set to 0.");
		testResults.put(ID_PAYLOADS_NBIRTH_QOS, setResult(packet.getQos().getQosNumber() == 0, PAYLOADS_NBIRTH_QOS));
		testResults.put(ID_MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_NBIRTH_QOS,
				setResult(packet.getQos().getQosNumber() == 0, ID_MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_NBIRTH_QOS));

		logger.debug("Check Req: NBIRTH messages MUST be published.");
		testResults.put(ID_TOPICS_NBIRTH_MQTT, setResult(true, TOPICS_NBIRTH_MQTT));

		logger.debug("Check Req: NBIRTH retained flag must be false.");
		testResults.put(ID_PAYLOADS_NBIRTH_RETAIN, setResult(!packet.getRetain(), PAYLOADS_NBIRTH_RETAIN));
		testResults.put(ID_MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_NBIRTH_RETAINED,
				setResult(!packet.getRetain(), MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_NBIRTH_RETAINED));

		// Topic check
		String topic = packet.getTopic();
		nbirthTopic = topic.equals(SparkplugTopic.nodeTopic(topicPrefix, TOPIC_ROOT_SP_PV_4_0, TOPIC_PATH_NBIRTH,
				edgeNodeId));
		testResults.put(ID_MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_NBIRTH_TOPIC,
				setResult(nbirthTopic, MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_NBIRTH_TOPIC));
		testResults.put(ID_TOPICS_NBIRTH_TOPIC, setResult(nbirthTopic, TOPICS_NBIRTH_TOPIC));

		// Payload checks
		PayloadOrBuilder sparkplugPayload = Utils.getSparkplugPayload(packet);

		testResults.put(ID_MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_NBIRTH_PAYLOAD,
				setResult(sparkplugPayload != null, MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_NBIRTH_PAYLOAD));

		if (sparkplugPayload != null) {
			logger.debug("Check Req: NBIRTH message must have Qos set to 0.");
			logger.debug(
					"Check Req: Every NBIRTH message MUST include a sequence number and it MUST have a value of 0.");
			boolean hasSeq = sparkplugPayload.getHeader().hasSeq();
			seq = sparkplugPayload.getHeader().getSeq();
			testResults.put(ID_PAYLOADS_NBIRTH_SEQ, setResult((hasSeq && seq == 0), PAYLOADS_NBIRTH_SEQ));
			testResults.put(ID_TOPICS_NBIRTH_SEQ_NUM, setResult((hasSeq && seq == 0), TOPICS_NBIRTH_SEQ_NUM));
			testResults.put(ID_PAYLOADS_SEQUENCE_NUM_REQ_NBIRTH,
					setResult((hasSeq && (Utils.isValidSeq(seq))), PAYLOADS_SEQUENCE_NUM_REQ_NBIRTH));

			testResults.put(ID_MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_NBIRTH_PAYLOAD_SEQ,
					setResult((hasSeq && (Utils.isValidSeq(seq))), MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_NBIRTH_PAYLOAD_SEQ));

			// receivedBirthTime::making sure that the payload timestamp is greater than (receivedBirthTime - 5 min) and
			// less than the
			logger.debug(
					"Check Req: NBIRTH messages MUST include a payload timestamp that denotes the time at which the message was published.");
			boolean bHasTimeStamp = false;
			if (sparkplugPayload.getHeader().hasTimestamp()) {
				long ts = sparkplugPayload.getHeader().getTimestamp();
				bHasTimeStamp = (ts > millisPastFiveMin && ts < (millisReceivedBirth));
			}
			testResults.put(ID_PAYLOADS_NBIRTH_TIMESTAMP, setResult(bHasTimeStamp, PAYLOADS_NBIRTH_TIMESTAMP));
			testResults.put(ID_TOPICS_NBIRTH_TIMESTAMP_1, setResult(bHasTimeStamp, TOPICS_NBIRTH_TIMESTAMP_1));

			logger.debug("Check Req: NBIRTH must include a bdSeq");
			List<Metric> metrics = sparkplugPayload.getContent().getMetricsList();
			Set<String> metric_names = new HashSet<String>();
			for (Metric m : metrics) {
				if (m.getName().equals("bdSeq")) {
					birthBdSeq = Utils.getLongValue(m);
				}

				if (m.hasName()) {
					String name = m.getName().toLowerCase();
					setShouldResultIfNotFail(testResults, !metric_names.contains(name),
							ID_CASE_SENSITIVITY_METRIC_NAMES, CASE_SENSITIVITY_METRIC_NAMES);
					metric_names.add(name);
				}

				// Identified by alias when the META assigned one, otherwise by name, so either
				// identifier satisfies this; requiring the name would fail every aliased Edge Node.
				if (!(m.hasAlias() || m.hasName()) || !Utils.hasValue(m)) {
					testResults.put(ID_TOPICS_NBIRTH_METRICS, setResult(false, TOPICS_NBIRTH_METRICS));
				} else if (testResults.get(ID_TOPICS_NBIRTH_METRICS) == null) {
					testResults.put(ID_TOPICS_NBIRTH_METRICS, setResult(true, TOPICS_NBIRTH_METRICS));
				}
				if (!Utils.hasValue(m)) {
					testResults.put(ID_OPERATIONAL_BEHAVIOR_DATA_PUBLISH_NBIRTH_VALUES,
							setResult(false, OPERATIONAL_BEHAVIOR_DATA_PUBLISH_NBIRTH_VALUES));
				} else {
					if (testResults.get(ID_OPERATIONAL_BEHAVIOR_DATA_PUBLISH_NBIRTH_VALUES) == null) {
						testResults.put(ID_OPERATIONAL_BEHAVIOR_DATA_PUBLISH_NBIRTH_VALUES,
								setResult(true, ID_OPERATIONAL_BEHAVIOR_DATA_PUBLISH_NBIRTH_VALUES));
					}
				}
			}

			testResults.put(ID_PAYLOADS_NBIRTH_BDSEQ, setResult(birthBdSeq != -1, PAYLOADS_NBIRTH_BDSEQ));
			testResults.put(ID_TOPICS_NBIRTH_BDSEQ_INCLUDED, setResult(birthBdSeq != -1, TOPICS_NBIRTH_BDSEQ_INCLUDED));

			testResults.put(ID_MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_NBIRTH_PAYLOAD_BDSEQ,
					setResult(birthBdSeq == deathBdSeq, MESSAGE_FLOW_EDGE_NODE_BIRTH_PUBLISH_NBIRTH_PAYLOAD_BDSEQ));

			testResults.put(ID_PAYLOADS_NBIRTH_BDSEQ_REPEAT,
					setResult(birthBdSeq == deathBdSeq, PAYLOADS_NBIRTH_BDSEQ_REPEAT));

			// A metric's definition is conveyed in the NMETA and NMMETA, not the NBIRTH, so an
			// NBIRTH carrying a definition component violates topics-nbirth-no-metadata.
			logger.debug(
					"Check req: The NBIRTH MUST NOT be used to convey a definition component of a metric.");
			Utils.setResultIfNotFail(testResults, countMetadata(metrics) == 0, ID_TOPICS_NBIRTH_NO_METADATA,
					TOPICS_NBIRTH_NO_METADATA);
			logger.debug("Check Req: NBIRTH bdSeq must match bdSeq provided in Will Message payload of connect packet");
			testResults.put(ID_PAYLOADS_NBIRTH_BDSEQ, setResult(birthBdSeq != -1, PAYLOADS_NBIRTH_BDSEQ));
			testResults.put(ID_TOPICS_NBIRTH_BDSEQ_INCLUDED, setResult(birthBdSeq != -1, TOPICS_NBIRTH_BDSEQ_INCLUDED));

			logger.debug("Check Req: NBIRTH bdSeq must match bdSeq provided in Will Message payload of connect packet");
			boolean bMatches = (birthBdSeq != -1 && deathBdSeq != -1 && birthBdSeq == deathBdSeq);
			testResults.put(ID_PAYLOADS_NDEATH_BDSEQ, setResult(bMatches, PAYLOADS_NDEATH_BDSEQ));
			testResults.put(ID_TOPICS_NBIRTH_BDSEQ_MATCHING, setResult(bMatches, TOPICS_NBIRTH_BDSEQ_MATCHING));

			checkPayloadsNameInDataRequirement(sparkplugPayload);
			checkPayloadsAliasAndNameRequirement(sparkplugPayload);
		}
	}

	@SpecAssertion(
			section = Sections.PAYLOADS_P_DBIRTH,
			id = ID_PAYLOADS_DBIRTH_QOS)
	@SpecAssertion(
			section = Sections.PAYLOADS_P_DBIRTH,
			id = ID_PAYLOADS_DBIRTH_RETAIN)
	@SpecAssertion(
			section = Sections.PAYLOADS_P_DBIRTH,
			id = ID_PAYLOADS_DBIRTH_TIMESTAMP)
	@SpecAssertion(
			section = Sections.PAYLOADS_P_DBIRTH,
			id = ID_PAYLOADS_DBIRTH_SEQ)
	@SpecAssertion(
			section = Sections.PAYLOADS_P_DBIRTH,
			id = ID_PAYLOADS_DBIRTH_SEQ_INC)
	@SpecAssertion(
			section = Sections.PAYLOADS_P_DBIRTH,
			id = ID_PAYLOADS_DBIRTH_ORDER)
	@SpecAssertion(
			section = Sections.PAYLOADS_DESC_DBIRTH,
			id = ID_TOPICS_DBIRTH_MQTT)
	@SpecAssertion(
			section = Sections.PAYLOADS_DESC_DBIRTH,
			id = ID_TOPICS_DBIRTH_TIMESTAMP_1)
	@SpecAssertion(
			section = Sections.PAYLOADS_DESC_DBIRTH,
			id = ID_TOPICS_DBIRTH_SEQ)
	@SpecAssertion(
			section = Sections.PAYLOADS_DESC_DBIRTH,
			id = ID_TOPICS_DBIRTH_METRICS)
	@SpecAssertion(
			section = Sections.PAYLOADS_DESC_DBIRTH,
			id = ID_TOPICS_DBIRTH_NO_METADATA)
	@SpecAssertion(
			section = Sections.OPERATIONAL_BEHAVIOR_DATA_PUBLISH,
			id = ID_OPERATIONAL_BEHAVIOR_DATA_PUBLISH_DBIRTH_VALUES)
	@SpecAssertion(
			section = Sections.OPERATIONAL_BEHAVIOR_DEVICE_SESSION_ESTABLISHMENT,
			id = ID_MESSAGE_FLOW_DEVICE_BIRTH_PUBLISH_DBIRTH_TOPIC)
	@SpecAssertion(
			section = Sections.OPERATIONAL_BEHAVIOR_DEVICE_SESSION_ESTABLISHMENT,
			id = ID_MESSAGE_FLOW_DEVICE_BIRTH_PUBLISH_DBIRTH_PAYLOAD)
	@SpecAssertion(
			section = Sections.OPERATIONAL_BEHAVIOR_DEVICE_SESSION_ESTABLISHMENT,
			id = ID_MESSAGE_FLOW_DEVICE_BIRTH_PUBLISH_DBIRTH_QOS)
	@SpecAssertion(
			section = Sections.OPERATIONAL_BEHAVIOR_DEVICE_SESSION_ESTABLISHMENT,
			id = ID_MESSAGE_FLOW_DEVICE_BIRTH_PUBLISH_DBIRTH_RETAINED)
	@SpecAssertion(
			section = Sections.OPERATIONAL_BEHAVIOR_DEVICE_SESSION_ESTABLISHMENT,
			id = ID_MESSAGE_FLOW_DEVICE_BIRTH_PUBLISH_NBIRTH_WAIT)
	@SpecAssertion(
			section = Sections.OPERATIONAL_BEHAVIOR_DEVICE_SESSION_ESTABLISHMENT,
			id = ID_MESSAGE_FLOW_DEVICE_BIRTH_PUBLISH_DBIRTH_MATCH_EDGE_NODE_TOPIC)
	@SpecAssertion(
			section = Sections.OPERATIONAL_BEHAVIOR_DEVICE_SESSION_ESTABLISHMENT,
			id = ID_MESSAGE_FLOW_DEVICE_BIRTH_PUBLISH_DBIRTH_PAYLOAD)
	@SpecAssertion(
			section = Sections.PAYLOADS_P_NDATA,
			id = ID_PAYLOADS_NDATA_ORDER)
	@SpecAssertion(
			section = Sections.PAYLOADS_P_DDATA,
			id = ID_PAYLOADS_DDATA_ORDER)
	@SpecAssertion(
			section = Sections.TOPICS_BIRTH_MESSAGE_DBIRTH,
			id = ID_TOPICS_DBIRTH_TOPIC)
	@SpecAssertion(
			section = Sections.OPERATIONAL_BEHAVIOR_CASE_SENSITIVITY,
			id = ID_CASE_SENSITIVITY_METRIC_NAMES)
	public void checkDBirth(final @NotNull PublishPacket packet) {
		Date receivedBirth = new Date();
		long millisReceivedBirth = receivedBirth.getTime();
		long millisPastFiveMin = millisReceivedBirth - (5 * 60 * 1000);

		testResults.put(ID_MESSAGE_FLOW_DEVICE_BIRTH_PUBLISH_NBIRTH_WAIT,
				setResult(nbirthFound, MESSAGE_FLOW_DEVICE_BIRTH_PUBLISH_NBIRTH_WAIT));

		logger.debug("Check Req: NBIRTH message must have Qos set to 0");
		String prevResult = testResults.getOrDefault(ID_PAYLOADS_DBIRTH_QOS, "");
		if (!prevResult.contains(FAIL)) {
			boolean bValid = (packet.getQos().getQosNumber() == 0);
			if (prevResult.equals("")) {
				testResults.put(ID_PAYLOADS_DBIRTH_QOS, setResult(bValid, PAYLOADS_DBIRTH_QOS));
				testResults.put(ID_MESSAGE_FLOW_DEVICE_BIRTH_PUBLISH_DBIRTH_QOS,
						setResult(bValid, MESSAGE_FLOW_DEVICE_BIRTH_PUBLISH_DBIRTH_QOS));
			}
		}

		logger.debug("Check Req: NBIRTH retained flag must be false");
		prevResult = testResults.getOrDefault(ID_PAYLOADS_DBIRTH_RETAIN, "");
		if (!prevResult.contains(FAIL)) {
			if (prevResult.equals("")) {
				testResults.put(ID_PAYLOADS_DBIRTH_RETAIN, setResult(!packet.getRetain(), PAYLOADS_DBIRTH_RETAIN));
				testResults.put(ID_MESSAGE_FLOW_DEVICE_BIRTH_PUBLISH_DBIRTH_RETAINED,
						setResult(!packet.getRetain(), MESSAGE_FLOW_DEVICE_BIRTH_PUBLISH_DBIRTH_RETAINED));
			}
		}

		logger.debug("Check Req: DBIRTH Qos must be 0 and retained must be false");
		prevResult = testResults.getOrDefault(ID_TOPICS_DBIRTH_MQTT, "");
		if (!prevResult.contains(FAIL)) {
			boolean bValid = (testResults.get(ID_PAYLOADS_DBIRTH_QOS).equals(PASS)
					&& testResults.get(ID_PAYLOADS_DBIRTH_RETAIN).equals(PASS) && !prevResult.contains(FAIL));
			if (prevResult.equals("")) {
				testResults.put(ID_TOPICS_DBIRTH_MQTT, setResult(bValid, TOPICS_DBIRTH_MQTT));
			}
		}

		// Topic check
		String topic = packet.getTopic();
		SparkplugTopic dbirthTopic = SparkplugTopic.parse(topic);

		boolean goodTopic = dbirthTopic.isWellFormed() && TOPIC_ROOT_SP_PV_4_0.equals(dbirthTopic.getNamespace())
				&& topicPrefix.equals(dbirthTopic.getTopicPrefix())
				&& TOPIC_PATH_DBIRTH.equals(dbirthTopic.getMessageType())
				&& edgeNodeId.equals(dbirthTopic.getEdgeNodeId())
				&& deviceIds.keySet().contains(dbirthTopic.getDeviceId());

		testResults.put(ID_MESSAGE_FLOW_DEVICE_BIRTH_PUBLISH_DBIRTH_TOPIC,
				setResult(goodTopic, MESSAGE_FLOW_DEVICE_BIRTH_PUBLISH_DBIRTH_TOPIC));

		testResults.put(ID_MESSAGE_FLOW_DEVICE_BIRTH_PUBLISH_DBIRTH_TOPIC,
				setResult(goodTopic && nbirthTopic, MESSAGE_FLOW_DEVICE_BIRTH_PUBLISH_DBIRTH_TOPIC));

		testResults.put(ID_TOPICS_DBIRTH_TOPIC, setResult(goodTopic && nbirthTopic, TOPICS_DBIRTH_TOPIC));

		// Payload checks
		PayloadOrBuilder sparkplugPayload = Utils.getSparkplugPayload(packet);

		testResults.put(ID_MESSAGE_FLOW_DEVICE_BIRTH_PUBLISH_DBIRTH_MATCH_EDGE_NODE_TOPIC,
				setResult(sparkplugPayload != null, MESSAGE_FLOW_DEVICE_BIRTH_PUBLISH_DBIRTH_MATCH_EDGE_NODE_TOPIC));

		if (sparkplugPayload != null) {

			// making sure that the payload timestamp is greater than (recievedBirthTime - 5 min) and less than the
			// receivedBirthTime
			logger.debug(
					"Check Req: NBIRTH must include payload timestamp that denotes the time at which the message was published");
			prevResult = testResults.getOrDefault(ID_TOPICS_DBIRTH_TIMESTAMP_1, NOT_EXECUTED);
			boolean bValid = false;
			if (!prevResult.contains(FAIL)) {
				if (sparkplugPayload.getHeader().hasTimestamp()) {
					long millisPayload = sparkplugPayload.getHeader().getTimestamp();
					bValid = (millisPayload > millisPastFiveMin && millisPayload < (millisReceivedBirth));
				}
				if (prevResult.equals(NOT_EXECUTED)) {
					testResults.put(ID_TOPICS_DBIRTH_TIMESTAMP_1, setResult(bValid, TOPICS_DBIRTH_TIMESTAMP_1));
					testResults.put(ID_PAYLOADS_DBIRTH_TIMESTAMP, setResult(bValid, PAYLOADS_DBIRTH_TIMESTAMP));
				}
			}

			logger.debug("Check Req: DBIRTH must include a sequence number");
			prevResult = testResults.getOrDefault(ID_PAYLOADS_DBIRTH_SEQ, NOT_EXECUTED);
			if (!prevResult.contains(FAIL)) {
				if (prevResult.equals(NOT_EXECUTED)) {
					testResults.put(ID_PAYLOADS_DBIRTH_SEQ, setResult(sparkplugPayload.getHeader().hasSeq(), PAYLOADS_DBIRTH_SEQ));
				}
			}

			logger.debug(
					"Check Req: DBIRTH sequence number must have a value of one greater than the previous MQTT message from the "
							+ " edge node unless the previous MQTT message contained the maximum sequence number; in this case, sequence number must be 0.");
			prevResult = testResults.getOrDefault(ID_TOPICS_DBIRTH_SEQ, "");
			if (!prevResult.contains(FAIL)) {
				boolean bSeqValid = false;
				if (seq != Constants.MAX_SEQ) {
					if (sparkplugPayload.getHeader().hasSeq() && (sparkplugPayload.getHeader().getSeq() == (seq + 1))) {
						bSeqValid = true;
						seq = sparkplugPayload.getHeader().getSeq();
					}
				} else {
					if (sparkplugPayload.getHeader().hasSeq() && (sparkplugPayload.getHeader().getSeq() == 0)) {
						bSeqValid = true;
						seq = sparkplugPayload.getHeader().getSeq();
					}
				}
				if (prevResult.equals("")) {
					testResults.put(ID_TOPICS_DBIRTH_SEQ, setResult(bSeqValid, TOPICS_DBIRTH_SEQ));
					testResults.put(ID_PAYLOADS_DBIRTH_SEQ_INC, setResult(bSeqValid, PAYLOADS_DBIRTH_SEQ_INC));
				}
			}

			// A metric's definition is conveyed in the DMETA and DMMETA, not the DBIRTH, so a
			// DBIRTH carrying a definition component violates topics-dbirth-no-metadata.
			logger.debug(
					"Check req: The DBIRTH MUST NOT be used to convey a definition component of a metric.");
			Utils.setResultIfNotFail(testResults,
					countMetadata(sparkplugPayload.getContent().getMetricsList()) == 0,
					ID_TOPICS_DBIRTH_NO_METADATA, TOPICS_DBIRTH_NO_METADATA);

			checkPayloadsNameInDataRequirement(sparkplugPayload);
			checkPayloadsAliasAndNameRequirement(sparkplugPayload);

			Set<String> metric_names = new HashSet<String>();
			List<Metric> metrics = sparkplugPayload.getContent().getMetricsList();
			for (Metric m : metrics) {
				// Identified by alias when the META assigned one, otherwise by name, so either
				// identifier satisfies this; requiring the name would fail every aliased Edge Node.
				if (!(m.hasAlias() || m.hasName()) || !Utils.hasValue(m)) {
					testResults.put(ID_TOPICS_DBIRTH_METRICS, setResult(false, TOPICS_DBIRTH_METRICS));
				} else if (testResults.get(ID_TOPICS_DBIRTH_METRICS) == null) {
					testResults.put(ID_TOPICS_DBIRTH_METRICS, setResult(true, TOPICS_DBIRTH_METRICS));
				}

				if (m.hasName()) {
					String name = m.getName().toLowerCase();
					setShouldResultIfNotFail(testResults, !metric_names.contains(name),
							ID_CASE_SENSITIVITY_METRIC_NAMES, CASE_SENSITIVITY_METRIC_NAMES);
					metric_names.add(name);
				}

				if (!Utils.hasValue(m)) {
					testResults.put(ID_OPERATIONAL_BEHAVIOR_DATA_PUBLISH_DBIRTH_VALUES,
							setResult(false, OPERATIONAL_BEHAVIOR_DATA_PUBLISH_DBIRTH_VALUES));
				} else {
					if (testResults.get(ID_OPERATIONAL_BEHAVIOR_DATA_PUBLISH_DBIRTH_VALUES) == null) {
						testResults.put(ID_OPERATIONAL_BEHAVIOR_DATA_PUBLISH_DBIRTH_VALUES,
								setResult(true, OPERATIONAL_BEHAVIOR_DATA_PUBLISH_DBIRTH_VALUES));
					}
				}
			}

			testResults.put(ID_MESSAGE_FLOW_DEVICE_BIRTH_PUBLISH_DBIRTH_PAYLOAD,
					setResult(true, MESSAGE_FLOW_DEVICE_BIRTH_PUBLISH_DBIRTH_PAYLOAD));
		} else {
			testResults.put(ID_MESSAGE_FLOW_DEVICE_BIRTH_PUBLISH_DBIRTH_PAYLOAD,
					setResult(false, MESSAGE_FLOW_DEVICE_BIRTH_PUBLISH_DBIRTH_PAYLOAD));
		}

		// if this was the final dbirth to check, then we can end the test
		if (!Arrays.asList(deviceIds.values().toArray()).contains(false)) {

			logger.debug(
					"Check Req: DBIRTH must be sent before any NDATA/DDATA messages are published by the edge node");
			boolean bValid = !(ndataFound || ddataFound);
			testResults.put(ID_PAYLOADS_DBIRTH_ORDER, setResult(bValid, PAYLOADS_DBIRTH_ORDER));

			testResults.put(ID_PAYLOADS_NDATA_ORDER, setResult(!ndataFound, PAYLOADS_NDATA_ORDER));

			testResults.put(ID_PAYLOADS_DDATA_ORDER, setResult(!ddataFound, PAYLOADS_DDATA_ORDER));

			checkSubscribeTopics();
			theTCK.endTest();
		}
	}

	/**
	 * Counts the metrics carrying a definition component, which a BIRTH must not convey. The
	 * definition components are datatype, is_transient, properties, metadata, the Command
	 * Definition and the Template Definition, so all six are counted rather than the datatype
	 * alone.
	 */
	private int countMetadata(List<Metric> metrics) {
		if (metrics != null) {
			final AtomicInteger metadataCnt = new AtomicInteger();
			metrics.forEach(m -> {
				if (m.hasDatatype() || m.hasIsTransient() || m.hasProperties() || m.hasMetadata()
						|| m.hasCommand() || isTemplateDefinition(m)) {
					metadataCnt.incrementAndGet();
				}
			});
			return metadataCnt.get();
		}
		return 0;
	}

	/**
	 * A Template Definition rides in the metric value field but is a definition component, so it is
	 * counted alongside the others. A Template Instance is a value and is not.
	 */
	private boolean isTemplateDefinition(Metric m) {
		return m.hasValue() && m.getValue().hasTemplateValue() && m.getValue().getTemplateValue().getIsDefinition();
	}

	@SpecAssertion(
			section = Sections.OPERATIONAL_BEHAVIOR_EDGE_NODE_SESSION_ESTABLISHMENT,
			id = ID_MESSAGE_FLOW_EDGE_NODE_NCMD_SUBSCRIBE)
	@SpecAssertion(
			section = Sections.OPERATIONAL_BEHAVIOR_DEVICE_SESSION_ESTABLISHMENT,
			id = ID_MESSAGE_FLOW_DEVICE_DCMD_SUBSCRIBE)
	public void checkSubscribeTopics() {
		testResults.put(ID_MESSAGE_FLOW_EDGE_NODE_NCMD_SUBSCRIBE,
				setResult(ncmdFound, MESSAGE_FLOW_EDGE_NODE_NCMD_SUBSCRIBE));

		// TODO: this assertion only applies if the device supports writing to outputs (an input parameter?
		testResults.put(ID_MESSAGE_FLOW_DEVICE_DCMD_SUBSCRIBE,
				setResult(dcmdFound, MESSAGE_FLOW_DEVICE_DCMD_SUBSCRIBE));
	}
}
