package org.example.redis;

import org.example.BaseIntegrationTest;
import org.example.domain.resultannouncer.IsWinnerResultRepository;
import org.example.domain.resultannouncer.ResultAnnouncerFacade;
import org.example.domain.resultchecker.LotteryResult;
import org.example.domain.resultchecker.PlayerRepository;
import org.example.domain.resultchecker.ResultCheckerFacade;
import org.example.infrastructure.loginandregister.controller.dto.JwtResponseDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.cache.CacheManager;
import org.springframework.context.ApplicationContext;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
@SpringBootTest(properties = {
        "spring.task.scheduling.enabled=false"
})
@ActiveProfiles({"integration", "redis"})
public class RedisCacheIntegrationTest extends BaseIntegrationTest {

    @Container
    private static final GenericContainer<?> REDIS = new GenericContainer<>("redis:latest")
            .withExposedPorts(6379);

    @Autowired
    CacheManager cacheManager;

    @SpyBean
    PlayerRepository playerRepository;

    @Autowired
    IsWinnerResultRepository isWinnerResultRepository;

    @DynamicPropertySource
    public static void propertyOverride(DynamicPropertyRegistry registry) {
        registry.add("spring.data.mongodb.uri", mongoDBContainer::getReplicaSetUrl);
        registry.add("spring.redis.port", () -> REDIS.getFirstMappedPort().toString());
        registry.add("spring.cache.type", () -> "redis");
        registry.add("spring.cache.redis.time-to-live", () -> "PT1S");
    }

    @Test
    public void should_save_response_to_cache_and_then_invalidate_by_time_to_live() throws Exception {

        isWinnerResultRepository.deleteAll();

        playerRepository.save(
                LotteryResult.builder()
                        .hash("1")
                        .numbers(Set.of(1, 2, 3, 4, 5))
                        .correctNumbers(Set.of(1, 2, 3, 4, 5))
                        .drawDate(LocalDateTime.now())
                        .isWinner(true)
                        .build()
        );

        String jwtToken = registerAndLogin();

        // REQUEST #1 - cache MISS
        mockMvc.perform(get("/results/1")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(playerRepository, times(1)).findByHash("1");

        assertThat(cacheManager.getCacheNames())
                .contains("euroJackpot");

        // REQUEST #2 - cache HIT
        mockMvc.perform(get("/results/1")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(playerRepository, times(1)).findByHash("1");

        // Czekamy na wygaśnięcie cache
        await()
                .atMost(Duration.ofSeconds(5))
                .until(() -> cacheManager
                        .getCache("euroJackpot")
                        .get("1") == null);

        // REQUEST #3 - cache MISS po TTL

        isWinnerResultRepository.deleteAll();

        mockMvc.perform(get("/results/1")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(playerRepository, times(2)).findByHash("1");
    }

    private String registerAndLogin() throws Exception {
        ResultActions registerAction = mockMvc.perform(post("/register")
                .content("""
                        {
                        "username": "someUser",
                        "password": "somePassword"
                        }
                        """.trim())
                .contentType(MediaType.APPLICATION_JSON_VALUE)
        );

        registerAction.andExpect(status().isCreated());

        ResultActions successLoginRequest = mockMvc.perform(post("/token")
                .content("""
                        {
                        "username": "someUser",
                        "password": "somePassword"
                        }
                        """.trim())
                .contentType(MediaType.APPLICATION_JSON_VALUE)
        );

        MvcResult mvcResult = successLoginRequest.andExpect(status().isOk()).andReturn();
        String json = mvcResult.getResponse().getContentAsString();
        JwtResponseDto jwtResponse = objectMapper.readValue(json, JwtResponseDto.class);
        return jwtResponse.token();


    }


}

