/**
 * Copyright (c) 2022 Anja Helmbrecht-Schaar and others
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

import com.hivemq.extension.sdk.api.annotations.NotNull;

public class Constants {

	// Sparkplug 4 defines two topic namespaces, differing only in payload encoding: spPv4.0 for the
	// Google Protocol Buffers encoding and spJv4.0 for the JSON encoding. The TCK currently exercises
	// the Protocol Buffers namespace only; see issue #641 for the dual encoding work.
	//
	// Sparkplug 4 defines the topic as [topic_prefix/]namespace/message_type/edge_node_id with
	// optional trailing device_tokens: the group_id element has been removed, and the namespace is
	// no longer necessarily at topic level 0 because an optional topic_prefix may precede it. Parse
	// a topic with SparkplugTopic rather than indexing split levels against these constants.
	public static final @NotNull String TOPIC_ROOT_SP_PV_4_0 = "spPv4.0";
	public static final @NotNull String TOPIC_ROOT_SP_JV_4_0 = "spJv4.0";

	// The namespace constants Sparkplug 4 supersedes: 'spAv1.0' for the deprecated Sparkplug A and
	// 'spBv1.0' for Sparkplug B. Neither is a valid Sparkplug 4 namespace, so a topic published on
	// one is a violation of tck-id-topic-structure-namespace-a rather than a topic to ignore.
	public static final @NotNull String TOPIC_ROOT_SP_AV_1_0 = "spAv1.0";
	public static final @NotNull String TOPIC_ROOT_SP_BV_1_0 = "spBv1.0";

	// Sparkplug 4 sequence numbers are capped at this value and roll over to zero, replacing the
	// 0-255 range of Sparkplug 3.
	public static final long MAX_SEQ = Long.MAX_VALUE;
	public static final @NotNull String TOPIC_PATH_STATE = "STATE";
	// Per tck-id-topics-state-single-namespace a STATE message is always published on
	// spPv4.0/STATE/sparkplug_host_id whatever the payload encoding in use, so this derivation must
	// stay pinned to the Protocol Buffers namespace and must not follow a per-run encoding choice.
	public static final @NotNull String TOPIC_ROOT_STATE = TOPIC_ROOT_SP_PV_4_0 + "/" + TOPIC_PATH_STATE;
	public static final @NotNull String TOPIC_PATH_NMETA = "NMETA";
	public static final @NotNull String TOPIC_PATH_NMMETA = "NMMETA";
	public static final @NotNull String TOPIC_PATH_NBIRTH = "NBIRTH";
	public static final @NotNull String TOPIC_PATH_NREBIRTH = "NREBIRTH";
	public static final @NotNull String TOPIC_PATH_NDEATH = "NDEATH";
	public static final @NotNull String TOPIC_PATH_NCMD = "NCMD";
	public static final @NotNull String TOPIC_PATH_NDATA = "NDATA";
	public static final @NotNull String TOPIC_PATH_NRESP = "NRESP";
	public static final @NotNull String TOPIC_PATH_DMETA = "DMETA";
	public static final @NotNull String TOPIC_PATH_DMMETA = "DMMETA";
	public static final @NotNull String TOPIC_PATH_DBIRTH = "DBIRTH";
	public static final @NotNull String TOPIC_PATH_DREBIRTH = "DREBIRTH";
	public static final @NotNull String TOPIC_PATH_DDEATH = "DDEATH";
	public static final @NotNull String TOPIC_PATH_DCMD = "DCMD";
	public static final @NotNull String TOPIC_PATH_DDATA = "DDATA";
	public static final @NotNull String TOPIC_PATH_DRESP = "DRESP";
	// REBIRTH is the Host Application's request for an Edge Node to republish; it is distinct from
	// the NREBIRTH and DREBIRTH responses an Edge Node sends.
	public static final @NotNull String TOPIC_PATH_REBIRTH = "REBIRTH";

	public static final @NotNull String PASS = "PASS";
	public static final @NotNull String FAIL = "FAIL";
	public static final @NotNull String MAYBE = "MAYBE";
	public static final @NotNull String NOT_EXECUTED = "NOT EXECUTED";
	public static final @NotNull String NOT_YET_IMPLEMENTED = "NOT YET IMPLEMENTED";
	public static final @NotNull String EMPTY = "EMPTY";

	public static final String TCK_LOG_TOPIC = "SPARKPLUG_TCK/LOG";
	public static final String TCK_DEVICE_CONTROL_TOPIC = "SPARKPLUG_TCK/DEVICE_CONTROL";
	public static final String TCK_CONSOLE_PROMPT_TOPIC = "SPARKPLUG_TCK/CONSOLE_PROMPT";
	public static final String TCK_CONSOLE_TEST_CONTROL_TOPIC = "SPARKPLUG_TCK/TEST_CONTROL";
	public static final String TCK_RESULTS_TOPIC = "SPARKPLUG_TCK/RESULT";
	public static final String TCK_RESULTS_CONFIG_TOPIC = "SPARKPLUG_TCK/RESULT_CONFIG";
	public static final String TCK_CONFIG_TOPIC = "SPARKPLUG_TCK/CONFIG";
	public static final String TCK_CONSOLE_REPLY_TOPIC = "SPARKPLUG_TCK/CONSOLE_REPLY";

	public static final String TCK_HOST_CONTROL = "SPARKPLUG_TCK/HOST_CONTROL";
	public static final String SPARKPLUG_AWARE_ROOT = "$sparkplug/certificates/";

	//topic to create the Summary html from the TCK Log
	public static final String TCK_REPORT_TOPIC = "SPARKPLUG_TCK/REPORT";
	public static final String TCK_REPORT_DOWNLOAD_TOPIC = "SPARKPLUG_TCK/REPORT_DOWNLOAD";

	public enum Profile {
		HOST,
		EDGE,
		BROKER
	}

	public enum TestStatus {
		NONE,
		CONSOLE_RESPONSE,
		CONNECTING_DEVICE,
		RECEIVED_NODE_DATA,
		RECEIVED_DEVICE_DATA,
		REQUESTED_NODE_DATA,
		REQUESTED_DEVICE_DATA,
		PUBLISHED_NODE_DATA,
		PUBLISHED_DEVICE_DATA,
		KILLING_DEVICE,
		EXPECT_NODE_REBIRTH,
		EXPECT_NODE_BIRTH,
		EXPECT_NODE_COMMAND,
		EXPECT_DEVICE_REBIRTH,
		EXPECT_DEVICE_BIRTH,
		EXPECT_DEVICE_COMMAND,
		NDEATH_MESSAGE_RECEIVED,
		DDEATH_MESSAGE_RECEIVED,
		HOST_ONLINE,
		WRONG_HOST_ONLINE,
		HOST_OFFLINE,
		EXPECT_DEATHS,
		HOST_WRONG_TIMESTAMP,
		HOST_ONLINE_AGAIN,
		PUBLISH_DEVICE_DATA,
		DONT_EXPECT_DEATHS,
		DONT_EXPECT_BIRTHS,
		EXPECT_DEATHS_AND_BIRTHS,
		EXPECT_DEVICE_DEATH,
		EXPECT_HOST_RECONNECT,
		HOSTS_ONLINE,
		ENDING,
		START,
		DISCONNECTING_CLIENT,
		SENDING_NODE_REBIRTH,
		SENDING_DEVICE_REBIRTH
	}
}
