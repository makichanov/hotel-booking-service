package com.makichanov.hbs.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.makichanov.hbs.dto.HotelCreateRequest;
import com.makichanov.hbs.entity.*;
import com.makichanov.hbs.repository.AmenityRepository;
import com.makichanov.hbs.repository.HotelRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class HotelControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private HotelRepository hotelRepository;

    @Autowired
    private AmenityRepository amenityRepository;

    private HotelCreateRequest validHotelRequest;
    private Hotel savedHotel;

    @BeforeEach
    void setUp() {
        hotelRepository.deleteAll();
        amenityRepository.deleteAll();

        validHotelRequest = HotelCreateRequest.builder()
            .name("Test Hotel")
            .description("Test Description")
            .brand("Test Brand")
            .address(HotelCreateRequest.AddressDto.builder()
                .houseNumber(10)
                .street("Test Street")
                .city("Test City")
                .country("Test Country")
                .postCode("12345")
                .build())
            .contacts(HotelCreateRequest.ContactDto.builder()
                .phone("+123456789")
                .email("test@hotel.com")
                .build())
            .arrivalTime(HotelCreateRequest.ArrivalTimeDto.builder()
                .checkIn("14:00")
                .checkOut("12:00")
                .build())
            .build();

        savedHotel = createHotelViaService();
    }

    private Hotel createHotelViaService() {
        Hotel hotel = Hotel.builder()
            .name("Existing Hotel")
            .description("Existing Desc")
            .brand("Existing Brand")
            .address(Address.builder()
                .houseNumber(5)
                .street("Main St")
                .city("Minsk")
                .country("Belarus")
                .postCode("220004")
                .build())
            .contacts(Contact.builder()
                .phone("+375 17 309-80-00")
                .email("existing@hotel.com")
                .build())
            .arrivalTime(ArrivalTime.builder()
                .checkIn("14:00")
                .checkOut("12:00")
                .build())
            .amenities(new HashSet<>())
            .build();
        return hotelRepository.save(hotel);
    }

    @Test
    @DisplayName("GET /hotels - should return list of all hotels")
    void getAllHotelsTest() throws Exception {
        mockMvc.perform(get("/property-view/hotels"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
            .andExpect(jsonPath("$[0].name", is(savedHotel.getName())))
            .andExpect(jsonPath("$[0].address", containsString("Minsk")));
    }

    @Test
    @DisplayName("GET /hotels/{id} - should return full hotel info for existing id")
    void getExistingHotelByIdTest() throws Exception {
        mockMvc.perform(get("/property-view/hotels/{id}", savedHotel.getId()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id", is(savedHotel.getId().intValue())))
            .andExpect(jsonPath("$.name", is(savedHotel.getName())))
            .andExpect(jsonPath("$.brand", is(savedHotel.getBrand())))
            .andExpect(jsonPath("$.address.city", is(savedHotel.getAddress().getCity())))
            .andExpect(jsonPath("$.contacts.phone", is(savedHotel.getContacts().getPhone())))
            .andExpect(jsonPath("$.amenities", empty()));
    }

    @Test
    @DisplayName("GET /hotels/{id} - should return 404 for non-existing id")
    void getHotelByNonExistingIdTest() throws Exception {
        mockMvc.perform(get("/property-view/hotels/{id}", 9999L))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status", is(404)))
            .andExpect(jsonPath("$.error", is("Not Found")))
            .andExpect(jsonPath("$.message", containsString("Hotel not found")));
    }

    @Test
    @DisplayName("GET /search - should filter hotels by city")
    void searchHotelsByCityTest() throws Exception {
        mockMvc.perform(get("/property-view/search")
                .param("city", "Minsk"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1)))
            .andExpect(jsonPath("$[0].address", is(savedHotel.getAddress().toFormattedString())));

        mockMvc.perform(get("/property-view/search")
                .param("city", "London"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("GET /search - should filter by name (partial match)")
    void searchHotelsByNamePartTest() throws Exception {
        mockMvc.perform(get("/property-view/search")
                .param("name", "Exist"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1)))
            .andExpect(jsonPath("$[0].name", is(savedHotel.getName())));
    }

    @Test
    @DisplayName("POST /hotels - should create new hotel and return brief response")
    void createValidHotelTest() throws Exception {
        mockMvc.perform(post("/property-view/hotels")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validHotelRequest)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id", notNullValue()))
            .andExpect(jsonPath("$.name", is(validHotelRequest.getName())))
            .andExpect(jsonPath("$.address", containsString("Test Street")));

        List<Hotel> hotels = hotelRepository.findAll();
        assertThat(hotels).extracting(Hotel::getName).contains(validHotelRequest.getName());
    }

    @Test
    @DisplayName("POST /hotels - invalid request (missing required fields) should return 400 with validation errors")
    void createInvalidHotelTest() throws Exception {
        HotelCreateRequest invalidRequest = HotelCreateRequest.builder()
            .name("")
            .build();

        mockMvc.perform(post("/property-view/hotels")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status", is(400)))
            .andExpect(jsonPath("$.error", is("Bad Request")))
            .andExpect(jsonPath("$.validationErrors.name").exists());
    }

    @Test
    @DisplayName("POST /hotels/{id}/amenities - should add new amenities to hotel")
    void addValidAmenitiesToHotelTest() throws Exception {
        List<String> amenities = List.of("Free WiFi", "Pool", "Parking");

        mockMvc.perform(post("/property-view/hotels/{id}/amenities", savedHotel.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(amenities)))
            .andExpect(status().isNoContent());

        Hotel updatedHotel = hotelRepository.findByIdWithAmenities(savedHotel.getId()).orElseThrow();
        assertThat(updatedHotel.getAmenities()).extracting(Amenity::getName)
            .containsExactlyInAnyOrderElementsOf(amenities);

        mockMvc.perform(post("/property-view/hotels/{id}/amenities", savedHotel.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(List.of("Free WiFi"))))
            .andExpect(status().isNoContent());

        updatedHotel = hotelRepository.findByIdWithAmenities(savedHotel.getId()).orElseThrow();
        assertThat(updatedHotel.getAmenities()).hasSize(3);
    }

    @Test
    @DisplayName("POST /hotels/{id}/amenities - with empty list should do nothing and return 204")
    void addEmptyAmenitiesToHotelTest() throws Exception {
        mockMvc.perform(post("/property-view/hotels/{id}/amenities", savedHotel.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("[]"))
            .andExpect(status().isNoContent());

        Hotel hotel = hotelRepository.findById(savedHotel.getId()).orElseThrow();
        assertThat(hotel.getAmenities()).isEmpty();
    }

    @Test
    @DisplayName("POST /hotels/{id}/amenities - non-existing hotel should return 404")
    void addAmenitiesToNonExistingHotelTest() throws Exception {
        mockMvc.perform(post("/property-view/hotels/{id}/amenities", 9999L)
                .contentType(MediaType.APPLICATION_JSON)
                .content("[\"WiFi\"]"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.message", containsString("Hotel not found")));
    }

    @Test
    @DisplayName("GET /histogram/{param} - should return correct counts for city")
    void getHistogramByCityTest() throws Exception {
        Hotel anotherHotel = Hotel.builder()
            .name("Another Hotel")
            .brand("Brand2")
            .address(Address.builder()
                .city("Moscow")
                .country("Russia")
                .houseNumber(1)
                .street("Tverskaya")
                .postCode("12345")
                .build())
            .contacts(Contact.builder()
                .phone("+7 495 123-45-67")
                .email("another@hotel.com")
                .build())
            .arrivalTime(ArrivalTime.builder()
                .checkIn("14:00")
                .checkOut("12:00")
                .build())
            .amenities(new HashSet<>())
            .build();
        hotelRepository.save(anotherHotel);

        mockMvc.perform(get("/property-view/histogram/city"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.Minsk", is(1)))
            .andExpect(jsonPath("$.Moscow", is(1)));
    }

    @Test
    @DisplayName("GET /histogram/amenities - should return correct counts for amenities")
    void getHistogramByAmenitiesTest() throws Exception {
        Amenity wifi = amenityRepository.save(new Amenity(null, "Free WiFi"));
        Amenity pool = amenityRepository.save(new Amenity(null, "Pool"));
        savedHotel.getAmenities().add(wifi);
        savedHotel.getAmenities().add(pool);
        hotelRepository.save(savedHotel);

        Hotel hotel2 = Hotel.builder()
            .name("Hotel 2")
            .brand("BrandX")
            .address(Address.builder()
                .city("Minsk")
                .country("Belarus")
                .houseNumber(2)
                .street("Lenina")
                .postCode("220001")
                .build())
            .contacts(Contact.builder()
                .phone("+375 29 123-45-67")
                .email("hotel2@example.com")
                .build())
            .arrivalTime(ArrivalTime.builder()
                .checkIn("14:00")
                .checkOut("12:00")
                .build())
            .amenities(new HashSet<>())
            .build();
        hotel2.getAmenities().add(wifi);
        hotelRepository.save(hotel2);

        mockMvc.perform(get("/property-view/histogram/amenities"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.['Free WiFi']", is(2)))
            .andExpect(jsonPath("$.Pool", is(1)));
    }

    @Test
    @DisplayName("GET /histogram/{param} - invalid param should return 400")
    void getHistogramForInvalidParamTest() throws Exception {
        mockMvc.perform(get("/property-view/histogram/invalidParam"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message", containsString("Unsupported histogram parameter: invalidParam")));
    }
}