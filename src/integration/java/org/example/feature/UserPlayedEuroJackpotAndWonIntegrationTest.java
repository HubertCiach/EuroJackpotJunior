package org.example.feature;

import com.github.dockerjava.zerodep.shaded.org.apache.hc.client5.http.impl.Wire;
import com.github.tomakehurst.wiremock.client.WireMock;
import org.example.BaseIntegrationTest;
import org.example.domain.numbergenerator.Dto.WinningNumbersDto;
import org.example.domain.numbergenerator.NumberGeneratorFacade;
import org.example.domain.numbergenerator.RandomNumberGenerable;
import org.example.domain.numbergenerator.WinningNumbersNotFoundException;
import org.example.domain.numberreceiver.dto.NumberReceiverResponseDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;

import java.time.Duration;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class UserPlayedEuroJackpotAndWonIntegrationTest extends BaseIntegrationTest {

    @Autowired
    NumberGeneratorFacade numberGeneratorFacade;

    @Test
    public void should_user_win_and_system_should_generate_winners() throws Exception {

        //    step 1: external service returns 6 random numbers (1,2,3,4,5,6)
//        given
        wireMockServer.stubFor(WireMock.get("/api/v1.0/random?min=16max=996count=5")
                        .willReturn(WireMock.aResponse()
                                .withStatus(HttpStatus.OK.value())
                                .withHeader("Content-Type", "application/json")
                                .withBody("""
                                        [1, 2, 3, 4, 5]
                                        """.trim()
                                )));
        //    step 2: system fetched winning numbers for draw date: 19.11.2022 12:00
        LocalDateTime drawDate = LocalDateTime.of(2022, 11, 19, 12, 0, 0);
        await()
                .atMost(Duration.ofSeconds(20))
                .pollInterval(Duration.ofSeconds(1))
                .until(() -> {
                    try {
                        return !numberGeneratorFacade.retrieveWinningNumbersByDrawDate(drawDate).winningNumbers().isEmpty();
                    } catch (WinningNumbersNotFoundException e) {
                        return false;
                    }
                });
        //    step 3: user made POST /inputNumbers with 5 numbers (1, 2, 3, 4, 5) at 16-11-2022 10:00 and system returned OK(200) with message: “success” and Ticket (DrawDate:19.11.2022 12:00 (Saturday), TicketId: sampleTicketId)
        ResultActions performPostInputNumbers = mockMvc.perform(post("/inputNumbers")
                .content("""
                        {
                        "inputNumbers": [1,2,3,4,5]
                        }
                        """.trim()
                ).contentType(MediaType.APPLICATION_JSON)
        );

        MvcResult mvcResult = performPostInputNumbers.andExpect(status().isOk()).andReturn();
        String json = mvcResult.getResponse().getContentAsString();
        NumberReceiverResponseDto numberReceiverResponseDto = objectMapper.readValue(json, NumberReceiverResponseDto.class);
        assertAll(
                () -> assertThat(numberReceiverResponseDto.ticketDto().drawDate()).isEqualTo(drawDate),
                () -> assertThat(numberReceiverResponseDto.ticketDto().hash()).isNotNull(),
                () -> assertThat(numberReceiverResponseDto.message()).isEqualTo("SUCCESS")
        );


        //    step 4: user made GET /results/notExistingId and system returned 404(NOT_FOUND) and body with message (Not found for id: notExistingId and status NOT_FOUND)
        ResultActions performGetResultsWithNotExistingId = mockMvc.perform(get("/results/" + "notExistingId"));

        performGetResultsWithNotExistingId.andExpect(status().isNotFound())
                .andExpect(content().json("""
                        {
                        "message": "Not found for id: notExistingId",
                        "status": "NOT_FOUND"
                        }
                        """.trim()));

        //    step 5: 3 days and 1 minute passed, and it is 1 minute after the draw date (19.11.2022 12:01)
        //    step 6: system generated result for TicketId: sampleTicketId with draw date 19.11.2022 12:00, and saved it with 6 hits
        //    step 7: 3 hours passed, and it is 1 minute after announcement time (19.11.2022 15:01)
        //    step 8: user made GET /results/sampleTicketId and system returned 200 (OK)
    }

}
