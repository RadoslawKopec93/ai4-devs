package org.example.ex_02;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.AnswerPerson;

import java.io.IOException;
import java.io.InputStream;
import java.net.http.HttpClient;
import java.util.HashMap;
import java.util.List;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class MainEx02 {
    public String API_KEY = System.getenv("OPENAI_API_KEY");

    public HttpClient client = HttpClient.newHttpClient();
    public ObjectMapper mapper = new ObjectMapper();

    public Map<String, List<Coordinates>> readFile() throws IOException, InterruptedException {
        ObjectMapper mapper = new ObjectMapper();

        InputStream is = getClass()
                .getClassLoader()
                .getResourceAsStream("results.json");

        List<AnswerPerson> people =
                mapper.readValue(is, new TypeReference<List<AnswerPerson>>() {});

        Map<String, List<Coordinates>> coordinates = new HashMap<>();

        for(AnswerPerson p : people) {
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

            IO.println("Response TEST1:");
           System.out.println(response.body());
            List<Coordinates> cords = mapper.readValue(response.body(), new TypeReference<List<Coordinates>>() {});

            coordinates.put(p.getName(), cords);

            IO.println(cords.size());
            IO.println(coordinates);
        }
        return coordinates;
    }

    public void t() throws Exception {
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
              "name": "get_weather",
              "description": "Get weather in a city",
              "parameters": {
                "type": "object",
                "properties": {
                  "city": {
                    "type": "string",
                    "description": "City name"
                  }
                },
                "required": ["city"]
              }
            }
          }]
        }
        """.formatted(userQuestion);

        String response = callOpenAI(requestJson);

        JsonNode root = mapper.readTree(response);

        JsonNode toolCall = root.at("/choices/0/message/tool_calls/0");

        System.out.println(toolCall.toString());

        if (!toolCall.isMissingNode()) {

            String toolId = toolCall.get("id").asText();
            String functionName = toolCall.get("function").get("name").asText();
            String arguments = toolCall.get("function").get("arguments").asText();

            System.out.println("Model wants to call: " + functionName);
            System.out.println("Arguments: " + arguments);

            JsonNode argsNode = mapper.readTree(arguments);
            String city = argsNode.get("city").asText();

            String functionResult = getWeather(city);

            String secondRequest = """
            {
              "model": "gpt-4.1",
              "messages": [
                {"role": "user", "content": "%s"},
                {
                  "role": "assistant",
                  "tool_calls": [{
                    "id": "%s",
                    "type": "function",
                    "function": {
                      "name": "%s",
                      "arguments": %s
                    }
                  }]
                },
                {
                  "role": "tool",
                  "tool_call_id": "%s",
                  "content": "%s"
                }
              ]
            }
            """.formatted(
                    userQuestion,
                    toolId,
                    functionName,
                    mapper.writeValueAsString(mapper.readTree(arguments)),
                    toolId,
                    functionResult
            );

            String finalResponse = callOpenAI(secondRequest);

            JsonNode finalJson = mapper.readTree(finalResponse);

            String finalText = finalJson
                    .at("/choices/0/message/content")
                    .asText();

            System.out.println("\nFinal answer:");
            System.out.println(finalText);
        } else {
            System.out.println("Model answered directly:");
            System.out.println(root.at("/choices/0/message/content").asText());
        }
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

    public String getWeather(String city) {

        if (city.equalsIgnoreCase("Warszawa"))
            return "15°C, pochmurno";

        if (city.equalsIgnoreCase("Kraków"))
            return "17°C, słonecznie";

        return "Brak danych pogodowych";
    }
}
