
/**
 * Copyright (c) 2022, 2024 Anja Helmbrecht-Schaar, Ian Craggs
 * <p>
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v2.0
 * which is available at https://www.eclipse.org/legal/epl-2.0/
 * <p>
 * SPDX-License-Identifier: EPL-2.0
 * <p>
 * Contributors:
 * Anja Helmbrecht-Schaar - initial implementation and documentation
 */
package org.eclipse.sparkplug.tck.test.edge;

import static org.eclipse.sparkplug.tck.test.common.Constants.TOPIC_PATH_DBIRTH;
import static org.eclipse.sparkplug.tck.test.common.Constants.TOPIC_PATH_DCMD;
import static org.eclipse.sparkplug.tck.test.common.Constants.TOPIC_PATH_DDATA;
import static org.eclipse.sparkplug.tck.test.common.Constants.TOPIC_PATH_NBIRTH;
import static org.eclipse.sparkplug.tck.test.common.Constants.TOPIC_PATH_NCMD;
import static org.eclipse.sparkplug.tck.test.common.Constants.TOPIC_PATH_NDATA;
import static org.eclipse.sparkplug.tck.test.common.Constants.TOPIC_PATH_NDEATH;
import static org.eclipse.sparkplug.tck.test.common.Constants.TOPIC_ROOT_SP_PV_4_0;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_PAYLOADS_ALIAS_NOT_ASSIGNED;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_PAYLOADS_METRIC_DEFINITION_COMPONENTS;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_PAYLOADS_METRIC_DATATYPE_VALUE;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_PAYLOADS_METRIC_DATATYPE_VALUE_TYPE;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_PAYLOADS_METRIC_PROPERTYVALUE_TYPE_REQ;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_PAYLOADS_METRIC_PROPERTYVALUE_TYPE_TYPE;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_PAYLOADS_METRIC_PROPERTYVALUE_TYPE_VALUE;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_PAYLOADS_TIMESTAMP_BIRTH_DATA_REQUIREMENT;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_PAYLOADS_NAME_REQUIREMENT;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_PAYLOADS_PROPERTYSET_KEYS_ARRAY_SIZE;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_PAYLOADS_PROPERTYSET_VALUES_ARRAY_SIZE;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_PAYLOADS_SEQUENCE_NUM_ALWAYS_INCLUDED;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_PAYLOADS_TEMPLATE_DEFINITION_IS_DEFINITION;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_PAYLOADS_TEMPLATE_DEFINITION_REF;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_PAYLOADS_TEMPLATE_INSTANCE_IS_DEFINITION;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_PAYLOADS_TEMPLATE_INSTANCE_REF;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_PAYLOADS_TEMPLATE_IS_DEFINITION;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_PAYLOADS_TEMPLATE_IS_DEFINITION_DEFINITION;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_PAYLOADS_TEMPLATE_IS_DEFINITION_INSTANCE;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_PAYLOADS_TEMPLATE_PARAMETER_NAME_REQUIRED;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_PAYLOADS_TEMPLATE_PARAMETER_NAME_TYPE;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_PAYLOADS_TEMPLATE_PARAMETER_TYPE_REQ;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_PAYLOADS_TEMPLATE_PARAMETER_TYPE_VALUE;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_PAYLOADS_TEMPLATE_PARAMETER_VALUE_TYPE;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_PAYLOADS_TEMPLATE_REF_DEFINITION;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_PAYLOADS_TEMPLATE_REF_INSTANCE;
import static org.eclipse.sparkplug.tck.test.common.Requirements.ID_PAYLOADS_TEMPLATE_VERSION;
import static org.eclipse.sparkplug.tck.test.common.Requirements.PAYLOADS_ALIAS_NOT_ASSIGNED;
import static org.eclipse.sparkplug.tck.test.common.Requirements.PAYLOADS_METRIC_DEFINITION_COMPONENTS;
import static org.eclipse.sparkplug.tck.test.common.Requirements.PAYLOADS_METRIC_DATATYPE_VALUE;
import static org.eclipse.sparkplug.tck.test.common.Requirements.PAYLOADS_METRIC_DATATYPE_VALUE_TYPE;
import static org.eclipse.sparkplug.tck.test.common.Requirements.PAYLOADS_METRIC_PROPERTYVALUE_TYPE_REQ;
import static org.eclipse.sparkplug.tck.test.common.Requirements.PAYLOADS_METRIC_PROPERTYVALUE_TYPE_TYPE;
import static org.eclipse.sparkplug.tck.test.common.Requirements.PAYLOADS_METRIC_PROPERTYVALUE_TYPE_VALUE;
import static org.eclipse.sparkplug.tck.test.common.Requirements.PAYLOADS_TIMESTAMP_BIRTH_DATA_REQUIREMENT;
import static org.eclipse.sparkplug.tck.test.common.Requirements.PAYLOADS_NAME_REQUIREMENT;
import static org.eclipse.sparkplug.tck.test.common.Requirements.PAYLOADS_PROPERTYSET_KEYS_ARRAY_SIZE;
import static org.eclipse.sparkplug.tck.test.common.Requirements.PAYLOADS_PROPERTYSET_VALUES_ARRAY_SIZE;
import static org.eclipse.sparkplug.tck.test.common.Requirements.PAYLOADS_SEQUENCE_NUM_ALWAYS_INCLUDED;
import static org.eclipse.sparkplug.tck.test.common.Requirements.PAYLOADS_TEMPLATE_DEFINITION_IS_DEFINITION;
import static org.eclipse.sparkplug.tck.test.common.Requirements.PAYLOADS_TEMPLATE_DEFINITION_REF;
import static org.eclipse.sparkplug.tck.test.common.Requirements.PAYLOADS_TEMPLATE_INSTANCE_IS_DEFINITION;
import static org.eclipse.sparkplug.tck.test.common.Requirements.PAYLOADS_TEMPLATE_INSTANCE_REF;
import static org.eclipse.sparkplug.tck.test.common.Requirements.PAYLOADS_TEMPLATE_IS_DEFINITION;
import static org.eclipse.sparkplug.tck.test.common.Requirements.PAYLOADS_TEMPLATE_IS_DEFINITION_DEFINITION;
import static org.eclipse.sparkplug.tck.test.common.Requirements.PAYLOADS_TEMPLATE_IS_DEFINITION_INSTANCE;
import static org.eclipse.sparkplug.tck.test.common.Requirements.PAYLOADS_TEMPLATE_PARAMETER_NAME_REQUIRED;
import static org.eclipse.sparkplug.tck.test.common.Requirements.PAYLOADS_TEMPLATE_PARAMETER_NAME_TYPE;
import static org.eclipse.sparkplug.tck.test.common.Requirements.PAYLOADS_TEMPLATE_PARAMETER_TYPE_REQ;
import static org.eclipse.sparkplug.tck.test.common.Requirements.PAYLOADS_TEMPLATE_PARAMETER_TYPE_VALUE;
import static org.eclipse.sparkplug.tck.test.common.Requirements.PAYLOADS_TEMPLATE_PARAMETER_VALUE_TYPE;
import static org.eclipse.sparkplug.tck.test.common.Requirements.PAYLOADS_TEMPLATE_REF_DEFINITION;
import static org.eclipse.sparkplug.tck.test.common.Requirements.PAYLOADS_TEMPLATE_REF_INSTANCE;
import static org.eclipse.sparkplug.tck.test.common.Requirements.PAYLOADS_TEMPLATE_VERSION;
import static org.eclipse.sparkplug.tck.test.common.Utils.setResult;
import static org.eclipse.sparkplug.tck.test.common.Utils.setResultIfNotFail;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.sparkplug.tck.sparkplug.Sections;
import org.eclipse.sparkplug.tck.test.Results;
import org.eclipse.sparkplug.tck.test.TCK;
import org.eclipse.sparkplug.tck.test.TCK.Utilities;
import org.eclipse.sparkplug.tck.test.TCKTest;
import org.eclipse.tahu.protobuf.SparkplugBProto.DataType;
import org.eclipse.tahu.protobuf.SparkplugBProto.Payload;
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
import com.hivemq.extension.sdk.api.packets.publish.PublishPacket;
import com.hivemq.extension.sdk.api.packets.subscribe.SubscribePacket;
import org.eclipse.sparkplug.tck.test.common.SparkplugTopic;
import org.eclipse.sparkplug.tck.test.common.Constants;

/**
 * This is the edge node Sparkplug payload validation.
 *
 * @author Anja Helmbrecht-Schaar
 */
@SpecVersion(
		spec = "sparkplug",
		version = "4.0.0-SNAPSHOT")
public class SendComplexDataTest extends TCKTest {

	private static final @NotNull Logger logger = LoggerFactory.getLogger("Sparkplug");
	public static final String PROPERTY_KEY_QUALITY = "Quality";

	public static final @NotNull List<String> testIds = List.of(ID_PAYLOADS_SEQUENCE_NUM_ALWAYS_INCLUDED,
			ID_PAYLOADS_METRIC_DATATYPE_VALUE_TYPE, ID_PAYLOADS_METRIC_DATATYPE_VALUE,
			ID_PAYLOADS_PROPERTYSET_KEYS_ARRAY_SIZE, ID_PAYLOADS_PROPERTYSET_VALUES_ARRAY_SIZE,
			ID_PAYLOADS_METRIC_PROPERTYVALUE_TYPE_TYPE, ID_PAYLOADS_METRIC_PROPERTYVALUE_TYPE_VALUE,
			ID_PAYLOADS_METRIC_PROPERTYVALUE_TYPE_REQ, ID_PAYLOADS_ALIAS_NOT_ASSIGNED,
			ID_PAYLOADS_METRIC_DEFINITION_COMPONENTS, ID_PAYLOADS_TIMESTAMP_BIRTH_DATA_REQUIREMENT,
			ID_PAYLOADS_NAME_REQUIREMENT,
			ID_PAYLOADS_TEMPLATE_IS_DEFINITION, ID_PAYLOADS_TEMPLATE_DEFINITION_IS_DEFINITION,
			ID_PAYLOADS_TEMPLATE_INSTANCE_IS_DEFINITION, ID_PAYLOADS_TEMPLATE_DEFINITION_REF,
			ID_PAYLOADS_TEMPLATE_INSTANCE_REF, ID_PAYLOADS_TEMPLATE_REF_DEFINITION,
			ID_PAYLOADS_TEMPLATE_IS_DEFINITION_DEFINITION, ID_PAYLOADS_TEMPLATE_IS_DEFINITION_INSTANCE,
			ID_PAYLOADS_TEMPLATE_VERSION, ID_PAYLOADS_TEMPLATE_REF_INSTANCE,
			ID_PAYLOADS_TEMPLATE_PARAMETER_NAME_REQUIRED, ID_PAYLOADS_TEMPLATE_PARAMETER_NAME_TYPE,
			ID_PAYLOADS_TEMPLATE_PARAMETER_VALUE_TYPE, ID_PAYLOADS_TEMPLATE_PARAMETER_TYPE_VALUE,
			ID_PAYLOADS_TEMPLATE_PARAMETER_TYPE_REQ);

	private final @NotNull TCK theTCK;
	private @NotNull Utilities utilities = null;

	private @NotNull String deviceId = null;
	private @NotNull String topicPrefix = null;
	private @NotNull String edgeNodeId = null;
	private @NotNull String hostApplicationId = null;
	private @NotNull long seqUnassigned = -1;

	// Host Application variables
	private boolean hostCreated = false;
	private @NotNull String testClientId = null;

	public SendComplexDataTest(TCK aTCK, Utilities utilities, String[] parms, Results.Config config) {
		logger.info("{}. Parameters: {} ", getName(), Arrays.asList(parms));
		theTCK = aTCK;
		this.utilities = utilities;

		if (parms.length < 3) {
			log("Not enough parameters: " + Arrays.toString(parms));
			log(getName() + " Parameters must be: hostId topicPrefix edgeNodeId {deviceId}");
			throw new IllegalArgumentException();
		}
		hostApplicationId = parms[0];
		topicPrefix = parms[1];
		edgeNodeId = parms[2];
		if (parms.length == 4) {
			deviceId = parms[3];
		}
		logger.info("Parameters are HostId: {}, TopicPrefix: {}, EdgeNodeId: {}, DeviceId: {}",
				hostApplicationId, topicPrefix,
				edgeNodeId, deviceId);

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
		Utils.setEndTest(getName(), testIds, testResults);
		reportResults(testResults);
	}

	public String getName() {
		return "Edge SendComplexData";
	}

	public String[] getTestIds() {
		return testIds.toArray(new String[0]);
	}

	public Map<String, String> getResults() {
		return testResults;
	}

	@Override
	public void connect(final @NotNull String clientId, final @NotNull ConnectPacket packet) {
		/* Determine if this the connect packet for the Edge node under test.
		 * Set the clientid if so. */
		Optional<WillPublishPacket> willPublishPacketOptional = packet.getWillPublish();
		if (willPublishPacketOptional.isPresent()) {
			WillPublishPacket willPublishPacket = willPublishPacketOptional.get();
			String willTopic = willPublishPacket.getTopic();
			if (willTopic.equals(SparkplugTopic.nodeTopic(topicPrefix, TOPIC_ROOT_SP_PV_4_0, TOPIC_PATH_NDEATH,
					edgeNodeId))) {
				testClientId = clientId;
				logger.info("Send data test - connect - client id is " + clientId);
			}
		}
	}

	@Override
	public void disconnect(String clientId, DisconnectPacket packet) {

	}

	@Override
	public void subscribe(final @NotNull String clientId, final @NotNull SubscribePacket packet) {

	}

	@Override
	public void publish(final @NotNull String clientId, final @NotNull PublishPacket packet) {
		final String topic = packet.getTopic();
		logger.info("Edge - Payload validation test - publish - topic: {}", topic);

		// ignore messages from clients we're not interested in
		if (testClientId != null && !clientId.equals(testClientId)) {
			logger.info("Ignoring message from {} when expecting {}", clientId, testClientId);
			return;
		}

		final SparkplugTopic sparkplugTopic = SparkplugTopic.parse(topic);

		// Gate on the parsed namespace rather than on the raw topic string: a topic published
		// beneath a topic_prefix does not start with the namespace element.
		if (!TOPIC_ROOT_SP_PV_4_0.equals(sparkplugTopic.getNamespace())) {
			logger.error("Skip Edge payload validation - no sparkplug payload.");
			return;
		}

		String cmd = sparkplugTopic.getMessageType();
		if (cmd == null) {
			return;
		}
		logger.info("Looking for {}", cmd);
		if (!topicPrefix.equals(sparkplugTopic.getTopicPrefix())
				|| !edgeNodeId.equals(sparkplugTopic.getEdgeNodeId())) {
			logger.error("TopicPrefix {} or edgeNodeId {} not matched.", topicPrefix, edgeNodeId);
			return;
		}
		// ignore device messages if we don't have a deviceId
		boolean isDataTopic = (deviceId != null && cmd.equals(TOPIC_PATH_DDATA)) || cmd.equals(TOPIC_PATH_NDATA);
		boolean isCommandTopic = (deviceId != null && cmd.equals(TOPIC_PATH_DCMD)) || cmd.equals(TOPIC_PATH_NCMD);
		if (deviceId != null && sparkplugTopic.getDeviceId() != null
				&& !deviceId.equals(sparkplugTopic.getDeviceId())) {
			logger.error("deviceId not matched.");
			return;
		}

		checkPropertiesValidType(packet, topic);
		checkSequenceNumberIncluded(packet, topic);

		if (isDataTopic) {
			checkDataTopicPayload(clientId, packet, topic);
		} else if (isCommandTopic) {
			checkCommandTopicPayload(clientId, packet, topic);
		} else {
			checkDatatypeValidType(packet);
		}

		checkTemplate(packet);

		// if we have results for every assertion, end the test
		// otherwise the user will have to end it
		if (testResults.size() == testIds.size()) {
			theTCK.endTest();
		} else {
			log(getName() + " " + testResults.size() + " results obtained out of " + testIds.size() + " total.");
		}
	}

	private void checkDataTopicPayload(final @NotNull String clientId, final @NotNull PublishPacket packet,
		final @NotNull String topic) {
		final PayloadOrBuilder sparkplugPayload = Utils.getSparkplugPayload(packet);
		if (sparkplugPayload != null) {
			checkPayloadsNameRequirement(sparkplugPayload);
			checkAliasInData(sparkplugPayload, topic);
			checkMetricsDefinitionComponents(sparkplugPayload, topic);
			checkPayloadsNameInDataRequirement(sparkplugPayload);
		} else {
			logger.error("Skip Edge payload validation - no sparkplug payload.");
		}
	}

	private void checkCommandTopicPayload(final @NotNull String clientId, final @NotNull PublishPacket packet,
		final @NotNull String topic) {
		final PayloadOrBuilder sparkplugPayload = Utils.getSparkplugPayload(packet);
		if (sparkplugPayload != null) {
			checkAliasInData(sparkplugPayload, topic);
			checkPayloadsNameRequirement(sparkplugPayload);
		} else {
			logger.error("Skip Edge payload validation - no sparkplug payload.");
		}
	}

	@SpecAssertion(
			section = Sections.PAYLOADS_P_PAYLOAD,
			id = ID_PAYLOADS_SEQUENCE_NUM_ALWAYS_INCLUDED)
	public void checkSequenceNumberIncluded(final @NotNull PublishPacket packet, String topic) {
		logger.debug(
				"Check Req: {} A sequence number MUST be included in the payload of every Sparkplug MQTT message except NDEATH messages.",
				ID_PAYLOADS_SEQUENCE_NUM_ALWAYS_INCLUDED);
		boolean isValid = false;
		final PayloadOrBuilder result = Utils.getSparkplugPayload(packet);
		if (result == null) {
			isValid = false;
			logger.error("Check req set for : {}", ID_PAYLOADS_SEQUENCE_NUM_ALWAYS_INCLUDED);
		} else {
			if (result.getHeader().hasSeq()) {
				if (Utils.isValidSeq(result.getHeader().getSeq())) {
					isValid = true;
				}
			} else if (topic.contains(TOPIC_PATH_NDEATH)) {
				isValid = true;
			}
		}
		testResults.put(ID_PAYLOADS_SEQUENCE_NUM_ALWAYS_INCLUDED,
				setResult(isValid, PAYLOADS_SEQUENCE_NUM_ALWAYS_INCLUDED));
	}

	@SpecAssertion(
			section = Sections.PAYLOADS_P_METRIC,
			id = ID_PAYLOADS_METRIC_DATATYPE_VALUE_TYPE)
	@SpecAssertion(
			section = Sections.PAYLOADS_P_METRIC,
			id = ID_PAYLOADS_METRIC_DATATYPE_VALUE)
	public void checkDatatypeValidType(final @NotNull PublishPacket packet) {
		boolean isValid_DataType = true;
		boolean isValid_DataTypeValue = true;

		logger.debug(
				"Check Req: {} The datatype MUST be carried as a value of the DataType enumeration, represented as the encoding in use defines (for JSON, see Scalar Value Mapping).",
				ID_PAYLOADS_METRIC_DATATYPE_VALUE_TYPE);

		PayloadOrBuilder result = Utils.getSparkplugPayload(packet);

		if (result == null) {
			isValid_DataType = false;
			isValid_DataTypeValue = false;
			logger.error("Check req set for : {}", ID_PAYLOADS_METRIC_DATATYPE_VALUE_TYPE);
		}

		logger.debug(
				"Check Req: The datatype MUST be one of the enumerated values as shown in the valid Sparkplug Data Types.");
		if (result != null) {
			for (Metric m : result.getContent().getMetricsList()) {
				if(!Utils.hasValidDatatype(m)){
					isValid_DataType = false;
					isValid_DataTypeValue = false;
					logger.error("Metric error {}", m);
					break;
				}
			}
		}

		setResultIfNotFail(testResults,isValid_DataType,ID_PAYLOADS_METRIC_DATATYPE_VALUE_TYPE,PAYLOADS_METRIC_DATATYPE_VALUE_TYPE);

		setResultIfNotFail(testResults,isValid_DataTypeValue,ID_PAYLOADS_METRIC_DATATYPE_VALUE,PAYLOADS_METRIC_DATATYPE_VALUE);
	}

	@SpecAssertion(
			section = Sections.PAYLOADS_P_PROPERTYSET,
			id = ID_PAYLOADS_PROPERTYSET_KEYS_ARRAY_SIZE)
	@SpecAssertion(
			section = Sections.PAYLOADS_P_PROPERTYSET,
			id = ID_PAYLOADS_PROPERTYSET_VALUES_ARRAY_SIZE)
	@SpecAssertion(
			section = Sections.PAYLOADS_P_PROPERTYVALUE,
			id = ID_PAYLOADS_METRIC_PROPERTYVALUE_TYPE_TYPE)
	@SpecAssertion(
			section = Sections.PAYLOADS_P_PROPERTYVALUE,
			id = ID_PAYLOADS_METRIC_PROPERTYVALUE_TYPE_VALUE)
	@SpecAssertion(
			section = Sections.PAYLOADS_P_PROPERTYVALUE,
			id = ID_PAYLOADS_METRIC_PROPERTYVALUE_TYPE_REQ)
	public void checkPropertiesValidType(final @NotNull PublishPacket packet, String topic) {
		boolean isValid_KeyArraySize = true;
		boolean isValid_PropertyValueType = true;
		boolean isValid_PropertyValueTypeValue = true;
		boolean isValid_PropertyValueTypeReq = true;

		PayloadOrBuilder result = Utils.getSparkplugPayload(packet);

		if (result == null) {
			isValid_KeyArraySize = false;
			isValid_PropertyValueType = false;
			isValid_PropertyValueTypeReq = false;
			logger.error("Check req set for : {}", Sections.PAYLOADS_P_PROPERTYVALUE);
		} else {
			logger.debug(
					"Check Req: {} The array of keys in a PropertySet MUST contain the same number of values included in the array of PropertyValue objects.",
					PAYLOADS_PROPERTYSET_KEYS_ARRAY_SIZE);
			logger.debug(
					"Check Req: {} The array of values in a PropertySet MUST contain the same number of items that are in the keys array.",
					PAYLOADS_PROPERTYSET_VALUES_ARRAY_SIZE);

			logger.debug(
					"Check Req: {} This MUST be a value of the DataType enumeration, represented as the encoding in use defines (for JSON, see Scalar Value Mapping).",
					ID_PAYLOADS_METRIC_PROPERTYVALUE_TYPE_TYPE);
			logger.debug(
					"Check Req: {} This value MUST be one of the enumerated values as shown in the Sparkplug Basic Data Types or the Sparkplug Property Value Data Types.",
					ID_PAYLOADS_METRIC_PROPERTYVALUE_TYPE_VALUE);
			logger.debug(
					"Check Req: {} This MUST be included in Property Value Definitions in NBIRTH and DBIRTH messages.",
					ID_PAYLOADS_METRIC_PROPERTYVALUE_TYPE_REQ);

			for (Metric m : result.getContent().getMetricsList()) {
				if (m.hasProperties()
						&& m.getProperties().getValuesList().size() != m.getProperties().getKeysList().size()) {
					isValid_KeyArraySize = false;
				}
				for (int i = 0; i < m.getProperties().getValuesCount(); i++) {
					final Payload.TypedValue propertyValue = m.getProperties().getValues(i);
					if(!Utils.hasValidDatatype(propertyValue)){
						isValid_PropertyValueType = false;
						isValid_PropertyValueTypeValue = false;
					}
					if ((topic.contains(TOPIC_PATH_NBIRTH) || topic.contains(TOPIC_PATH_DBIRTH))
							&& Payload.TypedValue.ValueCase.VALUE_NOT_SET == propertyValue.getValueCase()) {
						isValid_PropertyValueTypeReq = false;
					}
				}
			}
		}
		testResults.put(ID_PAYLOADS_PROPERTYSET_KEYS_ARRAY_SIZE,
				setResult(isValid_KeyArraySize, PAYLOADS_PROPERTYSET_KEYS_ARRAY_SIZE));
		testResults.put(ID_PAYLOADS_PROPERTYSET_VALUES_ARRAY_SIZE,
				setResult(isValid_KeyArraySize, PAYLOADS_PROPERTYSET_VALUES_ARRAY_SIZE));

		setResultIfNotFail(testResults,isValid_PropertyValueType,ID_PAYLOADS_METRIC_PROPERTYVALUE_TYPE_TYPE,PAYLOADS_METRIC_PROPERTYVALUE_TYPE_TYPE);
		setResultIfNotFail(testResults,isValid_PropertyValueTypeValue,ID_PAYLOADS_METRIC_PROPERTYVALUE_TYPE_VALUE,PAYLOADS_METRIC_PROPERTYVALUE_TYPE_VALUE);
		setResultIfNotFail(testResults,isValid_PropertyValueTypeReq,ID_PAYLOADS_METRIC_PROPERTYVALUE_TYPE_REQ,PAYLOADS_METRIC_PROPERTYVALUE_TYPE_REQ);

	}

	// The assertion previously checked here, payloads-quality-value, tested quality carried as a
	// PropertySet property named "Quality" with the values 0, 192 or 500. In this version of the
	// specification quality is a Metric field carrying an OPC UA StatusCode, so this check no longer
	// corresponds to anything the specification defines; see the Sparkplug v4 TCK rewrite.

	@SpecAssertion(
			section = Sections.PAYLOADS_P_METRIC,
			id = ID_PAYLOADS_ALIAS_NOT_ASSIGNED)
	public void checkAliasInData(final @NotNull PayloadOrBuilder sparkplugPayload, String topic) {
		logger.debug(
				"Check Req: a metric is identified by its alias if the META assigned one, otherwise by its name.");

		boolean isValid = true;
		if (topic.contains(TOPIC_PATH_NDATA) || topic.contains(TOPIC_PATH_DDATA) || topic.contains(TOPIC_PATH_NCMD)
				|| topic.contains(TOPIC_PATH_DCMD)) {
			// Every metric must carry exactly one identifier. Which one is correct depends on
			// whether the META assigned an alias, which this test cannot see, so this is the
			// closest check available until the TCK handles the META messages.
			for (Metric m : sparkplugPayload.getContent().getMetricsList()) {
				final boolean hasName = m.hasName() && m.getName().length() > 0;
				if (hasName == m.hasAlias()) {
					isValid = false;
					break;
				}
			}
			Utils.setResultIfNotFail(testResults, isValid, ID_PAYLOADS_ALIAS_NOT_ASSIGNED,
					PAYLOADS_ALIAS_NOT_ASSIGNED);
		}
	}

	@SpecAssertion(
			section = Sections.PAYLOADS_P_METRIC,
			id = ID_PAYLOADS_METRIC_DEFINITION_COMPONENTS)
	public void checkMetricsDefinitionComponents(final @NotNull PayloadOrBuilder sparkplugPayload,
			String topic) {
		logger.debug(
				"Check Req: A definition component MUST NOT be included with a metric outside a META message.");
		boolean isValid = true;
		// Only NDATA and DDATA reach this check, because it is reached from the data topic path.
		// The command and response messages are left to the TCK work tracked by #669.
		//
		// Checks the definition components forbidden unconditionally in a DATA message: the
		// Metric's own datatype, which is separate from the TypedValue's, the is_transient flag,
		// the properties, and the Template structure a metric carries. MetaData and the command
		// field are conditional and are left to their own assertions: MetaData is required for a
		// file publish here, and a command field carries a Command Request or Response, which is a
		// role component rather than a Command Definition.
		if (topic.contains(TOPIC_PATH_NDATA) || topic.contains(TOPIC_PATH_DDATA)) {
			for (Metric m : sparkplugPayload.getContent().getMetricsList()) {
				if (m.hasDatatype() || m.hasIsTransient() || m.hasProperties()
						|| carriesTemplateDefinitionComponent(m)) {
					logger.info("On topic={} - Invalid payload: {}", topic, sparkplugPayload);
					isValid = false;
					break;
				}
			}
			Utils.setResultIfNotFail(testResults, isValid, ID_PAYLOADS_METRIC_DEFINITION_COMPONENTS,
					PAYLOADS_METRIC_DEFINITION_COMPONENTS);
		}
	}

	/**
	 * Returns whether the metric carries Template structure that belongs to a META message: a Template Definition, or
	 * the Parameters of a Template Instance, both of which are definition components. An Instance's member metrics are
	 * values and are not checked here.
	 *
	 * @param m the {@link Metric} to check
	 * @return true if the metric carries Template structure that a DATA message must not convey
	 */
	private boolean carriesTemplateDefinitionComponent(final @NotNull Metric m) {
		if (!m.hasValue() || !m.getValue().hasTemplateValue()) {
			return false;
		}
		return m.getValue().getTemplateValue().getIsDefinition()
				|| m.getValue().getTemplateValue().getParametersCount() > 0;
	}

	@SpecAssertion(
			section = Sections.PAYLOADS_P_METRIC,
			id = ID_PAYLOADS_NAME_REQUIREMENT)
	public void checkPayloadsNameRequirement(final @NotNull PayloadOrBuilder sparkplugPayload) {
		logger.debug("Check Req: The name MUST be included with every metric unless aliases are being used.");
		boolean isValid = true;
		for (Metric m : sparkplugPayload.getContent().getMetricsList()) {
			if (m.getIsNull() || !m.hasName() && !m.hasAlias()) {
				isValid = false;
				break;
			}
		}
		testResults.put(ID_PAYLOADS_NAME_REQUIREMENT, setResult(isValid, PAYLOADS_NAME_REQUIREMENT));
	}

	@SpecAssertion(
			section = Sections.PAYLOADS_P_METRIC,
			id = ID_PAYLOADS_TIMESTAMP_BIRTH_DATA_REQUIREMENT)
	public void checkPayloadsNameInDataRequirement(final @NotNull PayloadOrBuilder sparkplugPayload) {
		logger.debug(
				"Check Req: The timestamp MUST be included with every metric in all NBIRTH, DBIRTH, NDATA, and DDATA messages.");
		boolean isValid = true;
		for (Metric m : sparkplugPayload.getContent().getMetricsList()) {
			if (!m.hasTimestamp()) {
				isValid = false;
				break;
			}
		}
		testResults.put(ID_PAYLOADS_TIMESTAMP_BIRTH_DATA_REQUIREMENT,
				setResult(isValid, PAYLOADS_TIMESTAMP_BIRTH_DATA_REQUIREMENT));
	}

	@SpecAssertion(
			section = Sections.PAYLOADS_P_TEMPLATE,
			id = ID_PAYLOADS_TEMPLATE_IS_DEFINITION)
	@SpecAssertion(
			section = Sections.PAYLOADS_P_TEMPLATE,
			id = ID_PAYLOADS_TEMPLATE_DEFINITION_IS_DEFINITION)
	@SpecAssertion(
			section = Sections.PAYLOADS_P_TEMPLATE,
			id = ID_PAYLOADS_TEMPLATE_INSTANCE_IS_DEFINITION)
	@SpecAssertion(
			section = Sections.PAYLOADS_P_TEMPLATE,
			id = ID_PAYLOADS_TEMPLATE_DEFINITION_REF)
	@SpecAssertion(
			section = Sections.PAYLOADS_P_TEMPLATE,
			id = ID_PAYLOADS_TEMPLATE_REF_DEFINITION)
	@SpecAssertion(
			section = Sections.PAYLOADS_P_TEMPLATE,
			id = ID_PAYLOADS_TEMPLATE_INSTANCE_REF)
	@SpecAssertion(
			section = Sections.PAYLOADS_P_TEMPLATE,
			id = ID_PAYLOADS_TEMPLATE_IS_DEFINITION_DEFINITION)
	@SpecAssertion(
			section = Sections.PAYLOADS_P_TEMPLATE,
			id = ID_PAYLOADS_TEMPLATE_IS_DEFINITION_INSTANCE)
	@SpecAssertion(
			section = Sections.PAYLOADS_P_TEMPLATE,
			id = ID_PAYLOADS_TEMPLATE_REF_INSTANCE)
	@SpecAssertion(
			section = Sections.PAYLOADS_P_TEMPLATE,
			id = ID_PAYLOADS_TEMPLATE_VERSION)

	@SpecAssertion(
			section = Sections.PAYLOADS_P_TEMPLATE_PARAMETER,
			id = ID_PAYLOADS_TEMPLATE_PARAMETER_NAME_REQUIRED)
	@SpecAssertion(
			section = Sections.PAYLOADS_P_TEMPLATE_PARAMETER,
			id = ID_PAYLOADS_TEMPLATE_PARAMETER_NAME_TYPE)
	@SpecAssertion(
			section = Sections.PAYLOADS_P_TEMPLATE_PARAMETER,
			id = ID_PAYLOADS_TEMPLATE_PARAMETER_VALUE_TYPE)
	@SpecAssertion(
			section = Sections.PAYLOADS_P_TEMPLATE_PARAMETER,
			id = ID_PAYLOADS_TEMPLATE_PARAMETER_TYPE_VALUE)
	@SpecAssertion(
			section = Sections.PAYLOADS_P_TEMPLATE_PARAMETER,
			id = ID_PAYLOADS_TEMPLATE_PARAMETER_TYPE_REQ)
	public boolean checkTemplate(final @NotNull PublishPacket packet) {
		final PayloadOrBuilder sparkplugPayload = Utils.getSparkplugPayload(packet);
		boolean hasTemplate = false;
		for (Metric m : sparkplugPayload.getContent().getMetricsList()) {
			if (m.hasDatatype()) {
				DataType datatype = m.getDatatype();

				if (datatype == DataType.Template && m.getValue().hasTemplateValue()) {
					Payload.Template t = m.getValue().getTemplateValue();

					hasTemplate = true;

					// Template definitions must be in NBIRTH messages
					testResults.put(ID_PAYLOADS_TEMPLATE_IS_DEFINITION,
							setResult(t.hasIsDefinition(), PAYLOADS_TEMPLATE_IS_DEFINITION));

					if (t.hasIsDefinition()) {
						if (t.getIsDefinition()) {
							testResults.put(ID_PAYLOADS_TEMPLATE_DEFINITION_IS_DEFINITION,
									setResult(t.hasIsDefinition(), PAYLOADS_TEMPLATE_DEFINITION_IS_DEFINITION));
							testResults.put(ID_PAYLOADS_TEMPLATE_IS_DEFINITION_DEFINITION,
									setResult(t.hasIsDefinition() && t.getIsDefinition(),
											PAYLOADS_TEMPLATE_IS_DEFINITION_DEFINITION));
							// templateRef must be omitted
							testResults.put(ID_PAYLOADS_TEMPLATE_DEFINITION_REF,
									setResult(t.hasTemplateRef() == false, PAYLOADS_TEMPLATE_DEFINITION_REF));
							testResults.put(ID_PAYLOADS_TEMPLATE_REF_DEFINITION,
									setResult(t.hasTemplateRef() == false, PAYLOADS_TEMPLATE_REF_DEFINITION));
						} else {
							testResults.put(ID_PAYLOADS_TEMPLATE_INSTANCE_IS_DEFINITION,
									setResult(t.hasIsDefinition(), PAYLOADS_TEMPLATE_INSTANCE_IS_DEFINITION));
							testResults.put(ID_PAYLOADS_TEMPLATE_IS_DEFINITION_INSTANCE,
									setResult(t.hasIsDefinition() && (t.getIsDefinition() == false),
											PAYLOADS_TEMPLATE_IS_DEFINITION_INSTANCE));
							// templateRef must be included
							testResults.put(ID_PAYLOADS_TEMPLATE_INSTANCE_REF,
									setResult(t.hasTemplateRef(), PAYLOADS_TEMPLATE_INSTANCE_REF));
							boolean ref = false;
							if (t.hasTemplateRef()) {
								ref = Utils.checkUTF8String(t.getTemplateRef());
							}
							testResults.put(ID_PAYLOADS_TEMPLATE_REF_INSTANCE,
									setResult(ref, PAYLOADS_TEMPLATE_REF_INSTANCE));
						}
					}

					boolean version = true;
					if (t.hasVersion()) {
						version = Utils.checkUTF8String(t.getVersion());
					}
					testResults.put(ID_PAYLOADS_TEMPLATE_VERSION, setResult(version, PAYLOADS_TEMPLATE_VERSION));

					if (t.getParametersCount() > 0) {
						for (Payload.Template.Parameter p : t.getParametersList()) {

							if (t.getIsDefinition()) {
								testResults.put(ID_PAYLOADS_TEMPLATE_PARAMETER_NAME_REQUIRED,
										setResult(p.hasName(), PAYLOADS_TEMPLATE_PARAMETER_NAME_REQUIRED));
							}
							if (p.hasName()) {
								testResults.put(ID_PAYLOADS_TEMPLATE_PARAMETER_NAME_TYPE, setResult(
										Utils.checkUTF8String(p.getName()), PAYLOADS_TEMPLATE_PARAMETER_NAME_TYPE));
							}

							// -value-type asks that the type is a DataType enumeration value. DataType
							// is a closed enum, so an undeclared number never reaches the field: it is
							// retained as unknown field 1 of the TypedValue, which is the only evidence
							// the violation leaves. Scored outside the hasDatatype() guard below,
							// because that guard is false in exactly the case this assertion forbids.
							boolean isKnownType = p.getTypedValue().hasDatatype()
									|| !p.getTypedValue().getUnknownFields().hasField(1);
							setResultIfNotFail(testResults, isKnownType,
									ID_PAYLOADS_TEMPLATE_PARAMETER_VALUE_TYPE,
									PAYLOADS_TEMPLATE_PARAMETER_VALUE_TYPE);

							if (p.getTypedValue().hasDatatype()) {
								int curtype = p.getTypedValue().getDatatype().getNumber();
								// -type-value asks the narrower question: is it a Basic Data Type
								boolean isBasicType = curtype >= 0 && curtype <= DataType.DateTime.getNumber();
								if (!isBasicType) {
									logger.info("FOR {} the TYPE is: {} AND {}", p.getName(), curtype, p);
								}
								setResultIfNotFail(testResults, isBasicType,
										ID_PAYLOADS_TEMPLATE_PARAMETER_TYPE_VALUE,
										PAYLOADS_TEMPLATE_PARAMETER_TYPE_VALUE);
							}

							final String messageType =
									SparkplugTopic.parse(packet.getTopic()).getMessageType();
							if (TOPIC_PATH_NBIRTH.equals(messageType) || TOPIC_PATH_DBIRTH.equals(messageType)) {

								if (t.getIsDefinition()) {
									testResults.put(ID_PAYLOADS_TEMPLATE_PARAMETER_TYPE_REQ,
											setResult(p.getTypedValue().hasDatatype(), PAYLOADS_TEMPLATE_PARAMETER_TYPE_REQ));
								}
							}
						}
					}
				}
			}
		}
		return hasTemplate;
	}
}
