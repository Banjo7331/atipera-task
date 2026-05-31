package com.atipera.task;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class GithubControllerIntegrationTest {

    private static final WireMockServer WIRE_MOCK = new WireMockServer(wireMockConfig().dynamicPort());

    static {
        WIRE_MOCK.start();
    }

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @AfterAll
    static void stopWireMock() {
        WIRE_MOCK.stop();
    }

    @DynamicPropertySource
    static void overrideProperties(DynamicPropertyRegistry registry) {
        registry.add("github.base-url", () -> "http://localhost:" + WIRE_MOCK.port());
    }

    @BeforeEach
    void setUp() {
        WIRE_MOCK.resetAll();
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void returnsNonForkRepositoriesWithBranches() throws Exception {
        WIRE_MOCK.stubFor(WireMock.get(WireMock.urlEqualTo("/users/octocat/repos"))
                .willReturn(WireMock.aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                [
                                  {"name": "hello-world", "owner": {"login": "octocat"}, "fork": false},
                                  {"name": "forked-repo", "owner": {"login": "octocat"}, "fork": true},
                                  {"name": "spring-demo", "owner": {"login": "octocat"}, "fork": false}
                                ]
                                """)));

        WIRE_MOCK.stubFor(WireMock.get(WireMock.urlEqualTo("/repos/octocat/hello-world/branches"))
                .willReturn(WireMock.aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                [
                                  {"name": "main", "commit": {"sha": "abc123"}},
                                  {"name": "dev",  "commit": {"sha": "def456"}}
                                ]
                                """)));

        WIRE_MOCK.stubFor(WireMock.get(WireMock.urlEqualTo("/repos/octocat/spring-demo/branches"))
                .willReturn(WireMock.aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                [
                                  {"name": "main", "commit": {"sha": "111aaa"}}
                                ]
                                """)));

        mockMvc.perform(get("/api/v1/users/octocat/repositories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].repositoryName").value("hello-world"))
                .andExpect(jsonPath("$[0].ownerLogin").value("octocat"))
                .andExpect(jsonPath("$[0].branches.length()").value(2))
                .andExpect(jsonPath("$[0].branches[0].name").value("main"))
                .andExpect(jsonPath("$[0].branches[0].lastCommitSha").value("abc123"))
                .andExpect(jsonPath("$[0].branches[1].name").value("dev"))
                .andExpect(jsonPath("$[0].branches[1].lastCommitSha").value("def456"))
                .andExpect(jsonPath("$[1].repositoryName").value("spring-demo"))
                .andExpect(jsonPath("$[1].ownerLogin").value("octocat"))
                .andExpect(jsonPath("$[1].branches.length()").value(1))
                .andExpect(jsonPath("$[1].branches[0].name").value("main"))
                .andExpect(jsonPath("$[1].branches[0].lastCommitSha").value("111aaa"));
    }

    @Test
    void returnsNotFoundErrorResponseWhenUserDoesNotExist() throws Exception {
        WIRE_MOCK.stubFor(WireMock.get(WireMock.urlEqualTo("/users/ghost-user/repos"))
                .willReturn(WireMock.aResponse()
                        .withStatus(404)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {"message": "Not Found", "documentation_url": "https://docs.github.com/rest"}
                                """)));

        mockMvc.perform(get("/api/v1/users/ghost-user/repositories"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void returnsEmptyListWhenUserHasOnlyForks() throws Exception {
        WIRE_MOCK.stubFor(WireMock.get(WireMock.urlEqualTo("/users/forker/repos"))
                .willReturn(WireMock.aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                [
                                  {"name": "fork-one", "owner": {"login": "forker"}, "fork": true},
                                  {"name": "fork-two", "owner": {"login": "forker"}, "fork": true}
                                ]
                                """)));

        mockMvc.perform(get("/api/v1/users/forker/repositories"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }
}
