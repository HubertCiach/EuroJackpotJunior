package org.example.infrastructure.numbergenerator.http;

import lombok.AllArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.example.domain.numbergenerator.dto.GeneratedNumbers;
import org.example.domain.numbergenerator.RandomNumberGenerable;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@AllArgsConstructor
@Log4j2
public class RandomNumberGeneratorRestTemplate implements RandomNumberGenerable {

    private final RestTemplate restTemplate;
    public static final String RANDOM_NUMBER_SERVICE_PATH = "/api/v1.0/random";
    public static final int MAXIMAL_WINNING_MAIN_NUMBERS = 5;
    public static final int MAXIMAL_WINNING_EURO_NUMBERS = 2;
    public static final int MAIN_NUMBERS_COUNT = 5;
    public static final int MAIN_NUMBERS_LOWER_BAND = 1;
    public static final int MAIN_NUMBERS_UPPER_BAND = 50;
    public static final int EURO_NUMBERS_COUNT = 2;
    public static final int EURO_NUMBERS_LOWER_BAND = 1;
    public static final int EURO_NUMBERS_UPPER_BAND = 10;


    private final String uri;
    private final int port;

    @Override
    public GeneratedNumbers generate() {
        log.info("Started fetching winning numbers using http client");

        HttpHeaders headers = new HttpHeaders();
        final HttpEntity<HttpHeaders> requestEntity = new HttpEntity<>(headers);

        try {
            Set<Integer> mainNumbers = getMainNumbers(requestEntity);
            Set<Integer> euroNumbers = getEuroNumbers(requestEntity);

            return GeneratedNumbers.builder()
                    .mainNumbers(mainNumbers)
                    .euroNumbers(euroNumbers)
                    .build();

        } catch (ResourceAccessException | IllegalArgumentException e) {
            log.error("Error while fetching winning numbers using http client", e);
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR
            );
        }

//        try {
//            final ResponseEntity<List<Integer>> response = makeGetRequestForMainNumbers(MAIN_NUMBERS_COUNT, MAIN_NUMBERS_LOWER_BAND, MAIN_NUMBERS_UPPER_BAND, requestEntity);
//            Set<Integer> fiveDistinctNumbers = getFiveRandomDistinctNumbers(response);
//            if (fiveDistinctNumbers.size() != MAXIMAL_WINNING_MAIN_NUMBERS) {
//                log.error("Set is less than: {} Have to request one more time", MAIN_NUMBERS_COUNT);
//                throw new IllegalStateException("Could not generate 5 unique main numbers");
//            }
//        } catch (ResourceAccessException e) {
//            log.error("Error while fetching winning numbers using http client: " + e.getMessage());
//            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR);
//        } catch (IllegalArgumentException e) {
//            log.error("Error while fetching winning numbers using http client:" + e.getMessage());
//            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR);
//        }

//        try {
//            final ResponseEntity<List<Integer>> response = makeGetRequestForEuroNumbers(EURO_NUMBERS_COUNT, EURO_NUMBERS_LOWER_BAND, EURO_NUMBERS_UPPER_BAND, requestEntity);
//            Set<Integer> twoDistinctNumbers = getTwoRandomDistinctNumbers(response);
//            if (twoDistinctNumbers.size() != MAXIMAL_WINNING_EURO_NUMBERS) {
//                log.error("Set is less than: {} Have to request one more time", EURO_NUMBERS_COUNT);
//                throw new IllegalStateException("Could not generate 2 unique euro numbers");
//
//            }
//
//        } catch (ResourceAccessException e) {
//            log.error("Error while fetching winning numbers using http client: " + e.getMessage());
//            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR);
//        } catch (IllegalArgumentException e) {
//            log.error("Error while fetching winning numbers using http client:" + e.getMessage());
//            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR);
//        }
    }

    private ResponseEntity<List<Integer>> makeGetRequestForMainNumbers(int mainNumbersCount, int mainNumbersLowerBand, int mainNumbersUpperBand, HttpEntity<HttpHeaders> requestEntity) {
        final String url = UriComponentsBuilder.fromHttpUrl(getUrlForService(RANDOM_NUMBER_SERVICE_PATH))
                .queryParam("min", mainNumbersLowerBand)
                .queryParam("max", mainNumbersUpperBand)
                .queryParam("count", mainNumbersCount)
                .toUriString();
        ResponseEntity<List<Integer>> mainNumbers = restTemplate.exchange(
                url,
                HttpMethod.GET,
                requestEntity,
                new ParameterizedTypeReference<>() {
                });
        return mainNumbers;
    }

    private Set<Integer> getFiveRandomDistinctNumbers(ResponseEntity<List<Integer>> mainNumbers) {
        List<Integer> numbers = mainNumbers.getBody();
        if (numbers == null) {
            log.error("Response Body was null returning empty collection");
            throw new ResponseStatusException(HttpStatus.NO_CONTENT);
        }
        log.info("Success Response Body Returned: " + mainNumbers);
        Set<Integer> distinctNumbers = new HashSet<>(numbers);
        return distinctNumbers.stream()
                .limit(5)
                .collect(Collectors.toSet());
    }

    private ResponseEntity<List<Integer>> makeGetRequestForEuroNumbers(int euroNumbersCount, int euroNumbersLowerBand, int euroNumbersUpperBand, HttpEntity<HttpHeaders> requestEntity) {
        final String url = UriComponentsBuilder.fromHttpUrl(getUrlForService(RANDOM_NUMBER_SERVICE_PATH))
                .queryParam("min", euroNumbersLowerBand)
                .queryParam("max", euroNumbersUpperBand)
                .queryParam("count", euroNumbersCount)
                .toUriString();
        ResponseEntity<List<Integer>> euroNumbers = restTemplate.exchange(
                url,
                HttpMethod.GET,
                requestEntity,
                new ParameterizedTypeReference<>() {
                });
        return euroNumbers;
    }

    private Set<Integer> getTwoRandomDistinctNumbers(ResponseEntity<List<Integer>> euroNumbers) {
        List<Integer> numbers = euroNumbers.getBody();
        if (numbers == null) {
            log.error("Response Body was null returning empty collection");
            throw new ResponseStatusException(HttpStatus.NO_CONTENT);
        }
        log.info("Success Response Body Returned: " + euroNumbers);
        Set<Integer> distinctNumbers = new HashSet<>(numbers);
        return distinctNumbers.stream()
                .limit(2)
                .collect(Collectors.toSet());
    }

    private Set<Integer> getMainNumbers(HttpEntity<HttpHeaders> requestEntity) {
        ResponseEntity<List<Integer>> response =
                makeGetRequestForMainNumbers(
                        MAIN_NUMBERS_COUNT,
                        MAIN_NUMBERS_LOWER_BAND,
                        MAIN_NUMBERS_UPPER_BAND,
                        requestEntity
                );

        Set<Integer> numbers = getFiveRandomDistinctNumbers(response);

        if (numbers.size() != MAIN_NUMBERS_COUNT) {
            throw new IllegalStateException(
                    "Expected 5 distinct main numbers but received: " + numbers.size()
            );
        }

        return numbers;
    }
    private Set<Integer> getEuroNumbers(HttpEntity<HttpHeaders> requestEntity) {
        ResponseEntity<List<Integer>> response =
                makeGetRequestForEuroNumbers(
                        EURO_NUMBERS_COUNT,
                        EURO_NUMBERS_LOWER_BAND,
                        EURO_NUMBERS_UPPER_BAND,
                        requestEntity
                );
        Set<Integer> numbers = getTwoRandomDistinctNumbers(response);
        if (numbers.size() != EURO_NUMBERS_COUNT) {
            throw new IllegalStateException(
                    "Expected 2 distinct euro numbers but received: " + numbers.size()
            );
        }
        return numbers;
    }



    private String getUrlForService(String service) {
        return uri + ":" + port + service;
    }

}

