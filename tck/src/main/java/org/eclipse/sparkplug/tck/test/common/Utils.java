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

package org.eclipse.sparkplug.tck.test.common;

import static org.eclipse.sparkplug.tck.test.common.Constants.FAIL;
import static org.eclipse.sparkplug.tck.test.common.Constants.MAYBE;
import static org.eclipse.sparkplug.tck.test.common.Constants.NOT_EXECUTED;
import static org.eclipse.sparkplug.tck.test.common.Constants.PASS;
import static org.eclipse.sparkplug.tck.test.common.Constants.TOPIC_ROOT_SP_PV_4_0;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.eclipse.tahu.protobuf.SparkplugBProto.DataType;
import org.eclipse.tahu.protobuf.SparkplugBProto.Payload;
import org.eclipse.tahu.protobuf.SparkplugBProto.Payload.Metric;
import org.eclipse.tahu.protobuf.SparkplugBProto.Payload.Template.Parameter;
import org.eclipse.tahu.protobuf.SparkplugBProto.PayloadOrBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.protobuf.InvalidProtocolBufferException;
import com.hivemq.extension.sdk.api.annotations.NotNull;
import com.hivemq.extension.sdk.api.packets.publish.PublishPacket;
import com.hivemq.extension.sdk.api.services.Services;
import com.hivemq.extension.sdk.api.services.publish.RetainedPublish;

public class Utils {
	private static final @NotNull Logger logger = LoggerFactory.getLogger("Sparkplug");

	/**
	 * Set the not executed text for any test with a blank status
	 */
	public static @NotNull void setEndTest(final String name, final List<String> testIds,
			final Map<String, String> testResults) {
		testIds.forEach(test -> {
			if (!testResults.containsKey(test)) {
				// logger.info("Test {} - {} not yet executed. ", name, test);
				testResults.put(test, NOT_EXECUTED);
			}
		});
	}

	public static @NotNull String setResult(boolean bValid, String requirement) {
		return setResultWithStackTrace(bValid, requirement, 2);
	}

	private static @NotNull String setResultWithStackTrace(boolean bValid, String requirement, int element) {
		if (!bValid) {
			StackTraceElement[] elements = (new Exception()).getStackTrace();
			if (elements != null && elements.length > element) {
				final String result = FAIL + " " + requirement + " (" + elements[element] + ")";
				logger.debug(result);
				return result;
			} else {
				return FAIL + " " + requirement;
			}
		}
		return PASS;
	}

	private static @NotNull String setShouldResultWithStackTrace(boolean bValid, String requirement, int element) {
		if (!bValid) {
			StackTraceElement[] elements = (new Exception()).getStackTrace();
			if (elements != null && elements.length > element) {
				final String result = MAYBE + " " + requirement + " (" + elements[element] + ")";
				logger.debug(result);
				return result;
			} else {
				return MAYBE + " " + requirement;
			}
		}
		return PASS;
	}

	public static @NotNull String setShouldResult(boolean bValid, String requirement) {
		return bValid ? PASS : MAYBE + " " + requirement;
	}

	public static @NotNull boolean setShouldResult(Map<String, String> results, boolean result, String req_id,
			String req_desc) {
		results.put(req_id, setShouldResultWithStackTrace(result, req_desc, 2));
		return result;
	}

	public static @NotNull boolean setResult(Map<String, String> results, boolean result, String req_id,
			String req_desc) {
		results.put(req_id, setResultWithStackTrace(result, req_desc, 2));
		return result;
	}

	public static @NotNull boolean setResultIfNotFail(Map<String, String> results, boolean result, String req_id,
			String req_desc) {
		// A failure recorded by setResultWithStackTrace is FAIL followed by the requirement and
		// the call site; a bare FAIL is also stored directly in a few places, such as
		// SessionTerminationTest.clearResults. Testing the prefix covers both. Comparing for
		// equality matched only the bare form, so every decorated failure was overwritten by the
		// next value that passed.
		final String recorded = results.get(req_id);
		if (recorded == null || !recorded.startsWith(FAIL)) {
			results.put(req_id, setResultWithStackTrace(result, req_desc, 2));
		}
		return result;
	}

	public static @NotNull boolean setShouldResultIfNotFail(Map<String, String> results, boolean result, String req_id,
			String req_desc) {
		// Same as above: a recorded MAYBE carries the requirement text after it. A hard failure
		// is kept too, so a passing SHOULD check cannot erase a MUST failure recorded for the
		// same requirement.
		final String recordedShould = results.get(req_id);
		if (recordedShould == null
				|| !(recordedShould.startsWith(MAYBE) || recordedShould.startsWith(FAIL))) {
			results.put(req_id, setShouldResult(result, req_desc));
		}
		return result;
	}

	public static PayloadOrBuilder decode(ByteBuffer payload) {
		byte[] array = new byte[payload.remaining()];
		payload.get(array);
		try {
			Payload parsed = Payload.parseFrom(array);
			if (parsed.getPayloadContentCase() == Payload.PayloadContentCase.COMPRESSED) {
				// payload_content is a oneof, so a compressed payload has no Content and every
				// metric check downstream would silently see an empty list. The TCK does not
				// decompress yet, so flag it rather than reporting vacuous passes.
				logger.error("Compressed payload received; the TCK cannot yet inspect its metrics");
				return null;
			}
			return parsed;
		} catch (InvalidProtocolBufferException e) {
			logger.error("Payload Exception", e);
			return null;
		}
	}

	public static PayloadOrBuilder getSparkplugPayload(PublishPacket packet) {
		return getSparkplugPayload(packet, SparkplugTopic.parse(packet.getTopic()));
	}

	/**
	 * Decodes the Protocol Buffers payload of a message, given its already parsed topic.
	 * <p>
	 * The namespace is read from the parsed topic rather than from the start of the topic string.
	 * A Sparkplug 4 topic may carry a topic_prefix of any number of levels before the namespace
	 * element, so a string prefix test would reject every prefixed topic and hand the caller a null
	 * payload for a message that is perfectly valid.
	 *
	 * @param packet the received message
	 * @param topic the parsed topic of that message
	 * @return the decoded payload, or null when the message carries none or is not on the Protocol
	 *         Buffers namespace
	 */
	public static PayloadOrBuilder getSparkplugPayload(PublishPacket packet, SparkplugTopic topic) {
		final ByteBuffer payload = packet.getPayload().orElse(null);
		if (payload != null && TOPIC_ROOT_SP_PV_4_0.equals(topic.getNamespace())) {
			return decode(payload);
		}
		return null;
	}

	// Sparkplug 4 requires a sequence number between 0 and Constants.MAX_SEQ inclusive, where
	// MAX_SEQ is the capped rollover point. The field is an unsigned 64 bit integer on the wire but
	// decodes into a signed Java long, so a value above the cap arrives negative. Testing for a
	// non-negative long therefore accepts exactly the range the specification allows.
	public static boolean isValidSeq(long seq) {
		return seq >= 0;
	}

	public static long getNextSeq(long seq) {
		assert isValidSeq(seq);
		return (seq == Constants.MAX_SEQ) ? 0 : seq + 1;
	}

	// In v4 a Metric and a PropertySet entry both carry their value in a TypedValue, so one check
	// serves both. The value case expected for a given datatype is shared between them.
	// v3 carried every 32-bit value in int_value and every 64-bit value in long_value. v4 splits
	// each into a signed and an unsigned arm, so a check that used to be unambiguous now has to
	// accept either. These keep the call sites in the tests readable.
	public static boolean hasLongValue(Metric m) {
		Payload.TypedValue v = m.getValue();
		return v.hasInt64Value() || v.hasUint64Value();
	}

	public static long getLongValue(Metric m) {
		Payload.TypedValue v = m.getValue();
		return v.hasInt64Value() ? v.getInt64Value() : v.getUint64Value();
	}

	public static boolean hasIntValue(Metric m) {
		Payload.TypedValue v = m.getValue();
		return v.hasInt32Value() || v.hasUint32Value();
	}

	public static int getIntValue(Metric m) {
		Payload.TypedValue v = m.getValue();
		return v.hasInt32Value() ? v.getInt32Value() : v.getUint32Value();
	}

	private static Payload.TypedValue.ValueCase expectedValueCase(DataType datatype) {
		switch (datatype) {
			case Int8:
			case Int16:
			case Int32:
				return Payload.TypedValue.ValueCase.INT32_VALUE;
			case UInt8:
			case UInt16:
			case UInt32:
				return Payload.TypedValue.ValueCase.UINT32_VALUE;
			case Int64:
			case DateTime:
				return Payload.TypedValue.ValueCase.INT64_VALUE;
			case UInt64:
				return Payload.TypedValue.ValueCase.UINT64_VALUE;
			case Float:
				return Payload.TypedValue.ValueCase.FLOAT_VALUE;
			case Double:
				return Payload.TypedValue.ValueCase.DOUBLE_VALUE;
			case Boolean:
				return Payload.TypedValue.ValueCase.BOOLEAN_VALUE;
			case String:
			case UUID:
				return Payload.TypedValue.ValueCase.STRING_VALUE;
			case Bytes:
			case File:
			case Int8Array:
			case Int16Array:
			case Int32Array:
			case Int64Array:
			case UInt8Array:
			case UInt16Array:
			case UInt32Array:
			case UInt64Array:
			case FloatArray:
			case DoubleArray:
			case BooleanArray:
			case StringArray:
			case DateTimeArray:
				return Payload.TypedValue.ValueCase.BYTES_VALUE;
			case DataSet:
				return Payload.TypedValue.ValueCase.DATASET_VALUE;
			case Template:
				return Payload.TypedValue.ValueCase.TEMPLATE_VALUE;
			case PropertySet:
				return Payload.TypedValue.ValueCase.PROPERTYSET_VALUE;
			case PropertySetList:
				return Payload.TypedValue.ValueCase.PROPERTYSETS_VALUE;
			default:
				return Payload.TypedValue.ValueCase.VALUE_NOT_SET;
		}
	}

	public static boolean hasValidDatatype(Metric m) {
		if (!m.hasDatatype()) {
			// If the Metric does not have a datatype, assumed valid
			return true;
		}
		if (m.getDatatype() == DataType.Command) {
			// A Command metric carries its definition or invocation in the command field rather
			// than in a TypedValue, so it has no value case to match
			return m.hasCommand() && !m.hasValue();
		}
		Payload.TypedValue.ValueCase expected = expectedValueCase(m.getDatatype());
		if (m.getIsNull()) {
			// A null Metric sets no value case, so only the datatype is checked
			return expected != Payload.TypedValue.ValueCase.VALUE_NOT_SET;
		}
		return expected != Payload.TypedValue.ValueCase.VALUE_NOT_SET
				&& m.getValue().getValueCase() == expected;
	}

	public static boolean hasValidDatatype(Payload.TypedValue p) {
		if (!p.hasDatatype()) {
			// If the value does not carry a datatype, assumed valid
			return true;
		}
		Payload.TypedValue.ValueCase expected = expectedValueCase(p.getDatatype());
		if (p.getIsNull()) {
			return expected != Payload.TypedValue.ValueCase.VALUE_NOT_SET;
		}
		return expected != Payload.TypedValue.ValueCase.VALUE_NOT_SET && p.getValueCase() == expected;
	}

	public static boolean hasValue(Metric m) {
		if (m.hasIsNull() && m.getIsNull()) {
			// A null value is valid
			return true;
		}
		if (m.hasCommand()) {
			// A Command metric's payload is the command field. The Metric datatype is not consulted,
			// because a message that conveys no metric structure carries no Metric datatype to read.
			return true;
		}
		if (m.hasDatatype() && m.getDatatype() == DataType.Command) {
			// Declared a Command but carries no command field
			return false;
		}
		return m.hasValue()
				&& m.getValue().getValueCase() != Payload.TypedValue.ValueCase.VALUE_NOT_SET;
	}

	public static boolean hasValue(Parameter p) {
		// A v4 Template.Parameter carries its datatype and value in a TypedValue
		if (!p.hasTypedValue()) {
			return false;
		}
		Payload.TypedValue tv = p.getTypedValue();
		if (!tv.hasDatatype()) {
			return false;
		}
		if (tv.getIsNull()) {
			// A null value is valid, and sets no value case
			return true;
		}
		// Any arm counts. The specification restricts a parameter's type separately, in
		// payloads-template-parameter-type-value, which this helper does not check
		return tv.getValueCase() != Payload.TypedValue.ValueCase.VALUE_NOT_SET;
	}

	public static String getRetained(String topic) {
		String payload = null;
		final CompletableFuture<Optional<RetainedPublish>> getFuture =
				Services.retainedMessageStore().getRetainedMessage(topic);
		try {
			Optional<RetainedPublish> retainedPublishOptional = getFuture.get();
			if (retainedPublishOptional.isPresent()) {
				final RetainedPublish retainedPublish = retainedPublishOptional.get();
				ByteBuffer bpayload = retainedPublish.getPayload().orElseGet(null);
				if (bpayload != null) {
					payload = StandardCharsets.UTF_8.decode(bpayload).toString();
				}
			} else {
				logger.info("No retained message for topic: " + topic);
			}
		} catch (InterruptedException | ExecutionException e) {
			e.printStackTrace();
		}
		return payload;
	}

	public static AtomicBoolean checkHostApplicationIsOnline(String hostApplicationId) {
		// Check that the host application status is online
		AtomicBoolean hostOnline = new AtomicBoolean(false);
		String topic = Constants.TOPIC_ROOT_STATE + "/" + hostApplicationId;
		String payload = getRetained(topic);
		if (payload == null) {
			logger.info("No retained message for topic: " + topic);
		} else {
			try {
				ObjectMapper mapper = new ObjectMapper();
				StatePayload statePayload = mapper.readValue(payload, StatePayload.class);
				if (statePayload != null && statePayload.isOnline()) {
					hostOnline.set(true);
				}
			} catch (Exception e) {
				logger.error("Failed to handle state topic payload: {}", payload);
			}
		}
		logger.info("Is Host online? {}", hostOnline);
		return hostOnline;
	}

	public static boolean checkUTF8String(String inString) {
		// MUST be a valid UTF-8 string

		byte[] bytes = inString.getBytes(StandardCharsets.UTF_8);

		String utf8EncodedString = new String(bytes, StandardCharsets.UTF_8);

		boolean rc = false;
		if (inString.equals(utf8EncodedString)) {
			rc = true;
		}
		return rc;
	}

	public static StatePayload getHostPayload(String payloadString) {
		ObjectMapper mapper = new ObjectMapper();
		JsonNode json = null;
		try {
			json = mapper.readTree(payloadString);
			long retTimestamp = -1;
			if (json.has("timestamp")) {
				JsonNode timestamp = json.get("timestamp");
				if (timestamp.isLong()) {
					retTimestamp = timestamp.longValue();
					if (json.has("online")) {
						JsonNode online = json.get("online");
						if (online.isBoolean()) {
							return new StatePayload(online.booleanValue(), retTimestamp);
						}
					}
				}
			}
		} catch (Exception e) {
		}
		return null;
	}

	public static StatePayload getHostPayload(String payloadString, boolean expectOnline, boolean logMismatchErrors,
			long UTCWindow) {
		logger.debug("Incoming potential Host STATE payload: {}", payloadString);
		ObjectMapper mapper = new ObjectMapper();
		JsonNode json = null;
		try {
			json = mapper.readTree(payloadString);
		} catch (Exception e) {

		}

		boolean isValidPayload = false;
		boolean retOnline = false;
		long retTimestamp = -1;

		if (json != null) {
			if (json.has("timestamp")) {
				JsonNode timestamp = json.get("timestamp");
				if (timestamp.isLong()) {
					if (checkUTC(timestamp.longValue(), UTCWindow)) {
						isValidPayload = true;
						retTimestamp = timestamp.longValue();
					} else {
						logger.warn("StatePayload is invalid - Timestamp diff");
					}
				}
			}

			if (json.has("online")) {
				JsonNode online = json.get("online");
				if (online.isBoolean() && online.booleanValue() == expectOnline) {
					// valid - don't set isValidPayload as it might be false
				} else {
					isValidPayload = false;
					if (logMismatchErrors) {
						logger.warn("StatePayload is invalid - online={} - expected={}", online, expectOnline);
					} else {
						logger.debug("StatePayload is invalid - online={} - expected={}", online, expectOnline);
					}
				}
			} else {
				isValidPayload = false;
				logger.warn("StatePayload is invalid - online field is missing");
			}
		}

		if (isValidPayload) {
			logger.debug("Returning StatePaload with online={} timestamp={}", retOnline, retTimestamp);
			return new StatePayload(retOnline, retTimestamp);
		} else {
			return null;
		}
	}

	public static boolean checkUTC(long timestamp, long UTCwindow) {
		boolean result = false;

		Date now = new Date();
		long diff = now.getTime() - timestamp;

		if (diff == 0) {
			result = true; // Exactly the same so we're good.
		} else if (diff > 0) {
			// The timestamp is within the previous allowed interval.
			result = diff <= UTCwindow;
		} else if (diff < 0) {
			// The timestamp is within the next allowed interval.
			// This shouldn't happen unless clocks differ between machines
			// but we should allow for it.
			result = diff >= UTCwindow;
		}

		if (result == false) {
			logger.info("CheckUTC: timestamp diff " + diff);
		}
		return result;
	}

	public static String addQuotes(String string) {
		String result = string;
		if (result.contains(" ")) {
			result = "\"" + result + "\"";
		}
		return result;
	}

	public static String[] tokenize(String payload) {
		// find all tokens which are either plain tokens or
		// containing whitespaces and therefore surrounded with double quotes
		final Pattern tokenPattern = Pattern.compile("(\"[^\"]+\")|\\S+");
		final Matcher matcher = tokenPattern.matcher(payload.trim());
		final List<String> tokens = new ArrayList<>();
		while (matcher.find()) {
			tokens.add(matcher.group());
		}
		final String[] strings = tokens.stream().map(token -> {
			if (token.startsWith("\"") && token.endsWith("\"")) {
				return token.substring(1, token.length() - 1);
			} else {
				return token;
			}
		}).toArray(String[]::new);

		return strings;
	}
}
