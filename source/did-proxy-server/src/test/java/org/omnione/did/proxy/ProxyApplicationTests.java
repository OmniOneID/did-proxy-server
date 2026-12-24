/*
 * Copyright 2026 OmniOne.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.omnione.did.proxy;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.omnione.did.proxy.v1.api.IssuerFeign;
import org.omnione.did.proxy.v1.api.dto.InspectProposeIssueReqDto;
import org.omnione.did.proxy.v1.api.dto.InspectProposeRevokeReqDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class ProxyApplicationTests {
    private static HttpServer issuer;

    @BeforeAll
    static void startIssuer() throws IOException {
        issuer = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        for (String operation : new String[]{"issue", "revoke"}) {
            issuer.createContext("/issuer/api/v1/inspect-propose-" + operation, exchange -> {
                try (exchange) {
                    byte[] json = ("{\"txId\":\"" + operation + "\"}").getBytes(StandardCharsets.UTF_8);
                    exchange.getResponseHeaders().set("Content-Type", "application/json");
                    exchange.sendResponseHeaders(200, json.length);
                    exchange.getResponseBody().write(json);
                }
            });
        }
        issuer.start();
    }

    @DynamicPropertySource
    static void configureIssuer(DynamicPropertyRegistry registry) {
        registry.add("ISSUER_URL", () -> "http://127.0.0.1:" + issuer.getAddress().getPort());
    }

    @AfterAll
    static void stopIssuer() {
        issuer.stop(0);
    }

    @Test
    void usesConfiguredIssuerForIssuanceAndRevocation(@Autowired IssuerFeign client) {
        assertEquals("issue", client.inspectProposeIssue(InspectProposeIssueReqDto.builder().id("a").build()).getTxId());
        assertEquals("revoke", client.inspectProposeRevoke(InspectProposeRevokeReqDto.builder().id("b").build()).getTxId());
    }
}
