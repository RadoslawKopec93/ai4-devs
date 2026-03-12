package org.example.ex02.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.AnswerPerson;
import org.example.ex02.model.Coordinates;
import org.example.ex02.model.PowerPants;
import org.example.ex02.model.PowerPlantsData;
import org.example.model.Person;
import org.example.utils.CustomHttpClient;

import java.io.IOException;
import java.io.InputStream;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PowerPlantService {
    private static final String API_KEY = System.getenv("AI_DEVS_API_KEY");
    private static final String GET_POWER_PLANTS_LIST = "https://hub.ag3nts.org/data/"+API_KEY+"/findhim_locations.json";
    private static final String GET_PPL_LOCALIZATION = "https://hub.ag3nts.org/api/location";

    private CustomHttpClient customHttpClient;

    ObjectMapper objectMapper = new ObjectMapper();

    public PowerPlantService() {
        this.customHttpClient = new CustomHttpClient();
    }

    public void startEx02() throws IOException, InterruptedException {
        getPowerPlantsList();
        List<AnswerPerson> people = readFile();
        Map<String, List<Coordinates>> coordinatesMap = new LinkedHashMap<>();

        people.forEach((v) -> {
            Person person = new Person(v.getName(), v.getSurname(), API_KEY);

            try {
                List<Coordinates> coords = setGetPplLocalization(person);
                coordinatesMap.put(v.getName(), coords);
            } catch (IOException e) {
                throw new RuntimeException(e);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });
    }

    // Return list of power plants
    // Format : Zabrze PowerPlant[is_active=true, power=35 MW, code=PWR3847PL]
    public void getPowerPlantsList() throws IOException, InterruptedException {
        HttpRequest testGet = getCustomHttpClient().get(API_KEY,GET_POWER_PLANTS_LIST);
        HttpResponse<String> response = getCustomHttpClient().useRequest(testGet);

        //readValue is for parse json to java object
        PowerPants powerPlantsData = objectMapper.readValue(response.body(), PowerPants.class);
    }

    public List<AnswerPerson> readFile() throws IOException {
        ObjectMapper mapper = new ObjectMapper();

        InputStream is = getClass()
                .getClassLoader()
                .getResourceAsStream("results.json");

        List<AnswerPerson> people =
                mapper.readValue(is, new TypeReference<List<AnswerPerson>>() {
                });

        return people;
        //Map<String, List<Coordinates>> coordinates = new HashMap<>();
    }

    public List<Coordinates> setGetPplLocalization(Person person) throws IOException, InterruptedException {
        String json = objectMapper.writeValueAsString(person);

        HttpRequest request = this.customHttpClient.postWithJson(API_KEY, json, GET_PPL_LOCALIZATION);
        HttpResponse<String> response = this.customHttpClient.useRequest(request);

        IO.println("RESPONSE BODY");
        IO.println(response.body());

       // List<Coordinates> coordinates = objectMapper.readValue(response.body(), Coordinates.class);\

        //When the return json is an array we should use TypeReference like below
        List<Coordinates> coordinates = objectMapper.readValue(
                response.body(),
                new TypeReference<List<Coordinates>>() {}
        );

        return coordinates;
    }

    public CustomHttpClient getCustomHttpClient() {
        return customHttpClient;
    }

    public void setCustomHttpClient(CustomHttpClient customHttpClient) {
        this.customHttpClient = customHttpClient;
    }
}
