package org.example.apivalidationerror;

import org.example.BaseIntegrationTest;
import org.example.infrastructure.apivalidation.ApiValidationErrorDto;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ApiValidationFailedIntegrationTest extends BaseIntegrationTest {

    private static final String INPUT_NUMBERS_URL = "/inputNumbers";

    @Test
    @WithMockUser
    void shouldRejectRequestWhenMainNumbersAreEmpty() throws Exception {
        assertValidationError(
                """
                {
                    "mainNumbers": [],
                    "euroNumbers": [1, 2]
                }
                """,
                "mainNumbers must not be empty"
        );
    }

    @Test
    @WithMockUser
    void shouldRejectRequestWhenMainNumbersAreNull() throws Exception {
        assertValidationError(
                """
                {
                    "mainNumbers": null,
                    "euroNumbers": [1, 2]
                }
                """,
                "mainNumbers must not be null"
        );
    }

    @Test
    @WithMockUser
    void shouldRejectRequestWhenEuroNumbersAreEmpty() throws Exception {
        assertValidationError(
                """
                {
                    "mainNumbers": [1, 2, 3, 4, 5],
                    "euroNumbers": []
                }
                """,
                "euroNumbers must not be empty"
        );
    }

    @Test
    @WithMockUser
    void shouldRejectRequestWhenEuroNumbersAreNull() throws Exception {
        assertValidationError(
                """
                {
                    "mainNumbers": [1, 2, 3, 4, 5],
                    "euroNumbers": null
                }
                """,
                "euroNumbers must not be null"
        );
    }

    @Test
    @WithMockUser
    void shouldRejectRequestWhenBothNumberFieldsAreMissing() throws Exception {
        assertValidationError(
                """
                {}
                """,
                "mainNumbers must not be null",
                "euroNumbers must not be null"
        );
    }

    private void assertValidationError(
            String requestBody,
            String... expectedMessages
    ) throws Exception {

        var response = mockMvc.perform(
                        post(INPUT_NUMBERS_URL)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody)
                )
                .andExpect(status().isBadRequest())
                .andReturn()
                .getResponse();

        assertThat(response.getContentType())
                .startsWith(MediaType.APPLICATION_JSON_VALUE);

        ApiValidationErrorDto errorDto = objectMapper.readValue(
                response.getContentAsString(),
                ApiValidationErrorDto.class
        );

        assertThat(errorDto.status())
                .isEqualTo(HttpStatus.BAD_REQUEST);

        assertThat(errorDto.messages())
                .containsExactlyInAnyOrder(expectedMessages);
    }
}
