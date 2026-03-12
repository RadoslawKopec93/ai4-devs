package org.example.ex_02;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.AnswerPerson;
import org.example.ex02.model.PowerPlant;
import org.example.ex02.model.PowerPlantsData;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FunctionCalling {

    public String test_function(String dupa) {
        if (dupa.equals("test")) {
            return "TEST1";
        }
        return "TEST2";
    }

    public String second_one(String sex) {
        if (sex.equals("TEST1")) {
            return "FIRST";
        }
        return "SECOND";
    }


    public String API_KEY = System.getenv("OPENAI_API_KEY");
    public HttpClient client = HttpClient.newHttpClient();
    public ObjectMapper mapper = new ObjectMapper();

    public Map<String, List<Coordinates>> readFile() throws IOException, InterruptedException {
        ObjectMapper mapper = new ObjectMapper();

        InputStream is = getClass()
                .getClassLoader()
                .getResourceAsStream("results.json");

        List<AnswerPerson> people =
                mapper.readValue(is, new TypeReference<List<AnswerPerson>>() {
                });

        Map<String, List<Coordinates>> coordinates = new HashMap<>();

        for (AnswerPerson p : people) {
            CoordinatesPayload coordinatesPayload = new CoordinatesPayload(
                    "0b3cd2aa-f0f2-49d6-8ea0-73b628352717",
                    p.getName(),
                    p.getSurname()
            );

            //Serializuje za pomocą objectMappera do raw jsona
            String rawJson = mapper.writeValueAsString(coordinatesPayload);


            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://hub.ag3nts.org/api/location"))
                    .header("Authorization", "Bearer " + API_KEY)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(rawJson))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            //  IO.println("Response TEST1:");
            //   System.out.println(response.body());
            List<Coordinates> cords = mapper.readValue(response.body(), new TypeReference<List<Coordinates>>() {
            });

            coordinates.put(p.getName(), cords);

            // IO.println(cords.size());
            //  IO.println(coordinates);
        }
        return coordinates;
    }

    public PowerPlantsData getFileWithPowerPlants() throws IOException, InterruptedException {
        String uri = "https://hub.ag3nts.org/data/0b3cd2aa-f0f2-49d6-8ea0-73b628352717/findhim_locations.json";
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(uri))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        //  IO.println("Response:");
        //  IO.println(response.body());

        IO.println(response.body());

        PowerPlantsData power_plants = mapper.readValue(response.body(), PowerPlantsData.class);

        IO.println("Power Plants:");
       // IO.println(power_plants.getPower_plants());
        // IO.println(power_plants.size());
        // IO.println(power_plants);

        return power_plants;
        //  ArrayList<String> power_plants_names = new ArrayList<>();

        /*power_plants.forEach( (K,V) -> {
            power_plants_names.add(K);
        });*/
    }

    public List<HttpResponse<String>> findMan100() throws IOException, InterruptedException {
        Map<String, List<Coordinates>> namesAndCoordinates = readFile();

        Map<String, PowerPlant> power_plants = getFileWithPowerPlants().getPowerPlants();

        List<String> power_plants_names = new ArrayList<>();

        power_plants.forEach((K, V) -> {
            power_plants_names.add(K);
        });

        List<HttpResponse<String>> responses = new ArrayList<>();

        IO.println("Power Plants: " + namesAndCoordinates.size());




        namesAndCoordinates.forEach((K, V) -> {
            try {
              /*  String json = mapper.writeValueAsString(V);
                String json2 = mapper.writeValueAsString(power_plants_names);
                String q = "This is a list of coordinates: " + json + " Check if one of coordinates are close to one of the citi from this list: " + json2
                        + "Return the name of the city";

                String requestJson = """
                        {
                          "model": "gpt-5-mini",
                          "messages": [
                            {
                              "role": "user",
                              "content": "%s"
                            }
                          ]
                        }
                        """.formatted(q);

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create("https://api.openai.com/v1/chat/completions"))
                        .header("Content-Type", "application/json")
                        .header("Authorization", "Bearer " + API_KEY)
                        .POST(HttpRequest.BodyPublishers.ofString(requestJson))
                        .build();

                HttpResponse<String> response = client.send(
                        request,
                        HttpResponse.BodyHandlers.ofString()
                );
*/

                String json = mapper.writeValueAsString(V);
                String json2 = mapper.writeValueAsString(power_plants_names);
                /*String q = "This is a list of coordinates: " + json + " Check if one of coordinates are close to one of the citi from this list: " + json2
                        + "Return the name of the city";*/

                String q = "This is a list of coordinates: " + json + " daj mi nazwy miejsc na jakie one wskazują ";

                String escapedQ = mapper.writeValueAsString(q);
              //  IO.println("Escaped Q: " + escapedQ);
                String requestJson = """
                        {
                          "model": "gpt-5-mini",
                          "messages": [
                            {
                              "role": "user",
                              "content": %s
                            }
                          ]
                        }
                        """.formatted(escapedQ);

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create("https://api.openai.com/v1/chat/completions"))
                        .header("Content-Type", "application/json")
                        .header("Authorization", "Bearer " + API_KEY)
                        .POST(HttpRequest.BodyPublishers.ofString(requestJson))
                        .build();

                HttpResponse<String> response = client.send(
                        request,
                        HttpResponse.BodyHandlers.ofString()
                );

                //IO.println("Response:");
               // IO.println(response.body());
                responses.add(response);

            } catch (JsonProcessingException e) {
                throw new RuntimeException(e);
            } catch (IOException e) {
                throw new RuntimeException(e);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }

        });

        return responses;
    }

    public void test111 () {

        String json = "Want to check you was close the power plant";

        String requestJson = """
                        {
                          "model": "gpt-5-mini",
                          "messages": [
                            {"role": "user", "content": "%s"}
                          ],
                          "tools": [{
                            "type": "function",
                            "function": {
                              "name": "findMan100",
                              "description": "Get a man who was close power plant",
                              "parameters": {
                                "type": "object",
                                "properties": {
                                  "name": {
                                    "type": "string",
                                    "description": "Man name"
                                  }
                                },
                                "required": ["name"]
                              }
                            }
                          }]
                        }
                        """.formatted(json);
    }

    public void properTalk() throws Exception {
        String userQuestion = "Jaka jest pogoda w Warszawie?";

        String requestJson = """
                {
                  "model": "gpt-4.1",
                  "messages": [
                    {"role": "user", "content": "%s"}
                  ],
                  "tools": [{
                    "type": "function",
                    "function": {
                      "name": "test_function",
                      "description": "Get weather in a city",
                      "parameters": {
                        "type": "object",
                        "properties": {
                          "dupa": {
                            "type": "string",
                            "description": "Dupa name"
                          }
                        },
                        "required": ["dupa"]
                      }
                    }
                  }]
                }
                """.formatted(userQuestion);

        String response = callOpenAI(requestJson);

        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(response);

// wejście do tool_calls
        JsonNode toolCall = root
                .get("choices")
                .get(0)
                .get("message")
                .get("tool_calls")
                .get(0);

// arguments to string JSON
        String arguments = toolCall
                .get("function")
                .get("arguments")
                .asText();

// parsujemy drugi raz
        JsonNode args = mapper.readTree(arguments);

        String dupa = args.get("dupa").asText();

        System.out.println(dupa);

    }

    public void action() throws Exception {
        String userQuestion = "Jaka jest pogoda w Warszawie?";

        String test = "Dupa";

        String requestJson = """
                {
                  "model": "gpt-4.1",
                  "messages": [
                    {"role": "user", "content": "%s"}
                  ],
                  "tools": [{
                    "type": "function",
                    "function": {
                      "name": "test_function",
                      "description": "Get weather in a city",
                      "parameters": {
                        "type": "object",
                        "properties": {
                          "dupa": {
                            "type": "string",
                            "description": "%s name"
                          }
                        },
                        "required": ["dupa"]
                      }
                    }
                  }]
                }
                """.formatted(userQuestion, test);

        String response = callOpenAI(requestJson);

        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(response);

// wejście do tool_calls
        JsonNode toolCall = root
                .get("choices")
                .get(0)
                .get("message")
                .get("tool_calls")
                .get(0);

// arguments to string JSON
        String arguments = toolCall
                .get("function")
                .get("arguments")
                .asText();

// parsujemy drugi raz
        JsonNode args = mapper.readTree(arguments);

        String dupa = args.get("dupa").asText();

        System.out.println(dupa);
    }

    public String callOpenAI(String json) throws Exception {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.openai.com/v1/chat/completions"))
                .header("Authorization", "Bearer " + API_KEY)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

        IO.println("TEst:");
        IO.println(response.body());
        return response.body();
    }
}
