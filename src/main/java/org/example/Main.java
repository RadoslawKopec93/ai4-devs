package org.example;

import com.fasterxml.jackson.databind.json.JsonMapper;
import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.models.responses.Response;
import com.openai.models.responses.ResponseCreateParams;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.ex02.services.PowerPlantService;
import org.example.ex_02.FunctionCalling;
import org.example.ex_02.MainEx02;
import org.example.ex_02.power_plants_model.AccessDTO;
import org.example.ex_02.power_plants_model.Answer;
import org.example.ex_02.power_plants_model.Verify02;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    static void main() throws Exception {

        PowerPlantService powerPlantService = new PowerPlantService();
        powerPlantService.startEx02();

//50.3015, 18.7912 — Zabrze
        /*FunctionCalling f = new FunctionCalling();
        MainEx02 t = new MainEx02();*/
   /*     t.readFile();

        AccessDTO accessDTO = new AccessDTO("0b3cd2aa-f0f2-49d6-8ea0-73b628352717", "Cezary", "Żurek", 1987);

        ObjectMapper mapper = new ObjectMapper();
        String json = mapper.writeValueAsString(accessDTO);

        HttpClient client = HttpClient.newHttpClient();

        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create("https://hub.ag3nts.org/api/accesslevel"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> httpResponse = client.send(httpRequest, HttpResponse.BodyHandlers.ofString());

        IO.println("TEST 111");
        IO.println(httpResponse.body());

        Answer answer = new Answer("Cezary", "Żurek",1,"PWR3847PL");
        Verify02 verify02 = new Verify02("0b3cd2aa-f0f2-49d6-8ea0-73b628352717", "findhim", answer);
        String json2 = mapper.writeValueAsString(verify02);

        IO.println("json2");
        IO.println(json2);
        HttpRequest httpRequest2 = HttpRequest.newBuilder()
                .uri(URI.create("https://hub.ag3nts.org/verify"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json2))
                .build();

        HttpResponse<String> httpResponse2 = client.send(httpRequest2, HttpResponse.BodyHandlers.ofString());


        IO.println("TEST 22211111");
        IO.println(httpResponse2.body());*/

        /*f.getFileWithPowerPlants();
        var a = f.findMan100();

        a.forEach( (aa) -> {
            IO.println(aa.body());
        });*/
       // mainEx02.getFile();
       // t.readFile();
        /*HttpClient client = HttpClient.newHttpClient();*/



/*        System.out.println("test1");
        List<Person> people = CsvLoader.loadPeople("people.csv");

        for (Person p : people) {

        }

        String apiKey = System.getenv("OPENAI_API_KEY");
        if (apiKey == null) {
            System.err.println("Nie ustawiono OPENAI_API_KEY w środowisku!");
            return;
        }



        String[] t1 = people.stream()
                .map(Person::getJob)
                .toArray(String[]::new);


        HttpClient client = HttpClient.newHttpClient();
        StringBuilder sentences = new StringBuilder();

        for (int i = 0; i < t1.length; i++) {
            sentences.append(i + 1)
                    .append(". ")
                    .append(t1[i])
                    .append("\\n");
        }


        String json = """
{
  "model": "gpt-5-mini",
  "response_format": {
    "type": "json_schema",
    "json_schema": {
      "name": "classification_response",
      "schema": {
        "type": "object",
        "properties": {
          "results": {
            "type": "array",
            "items": {
              "type": "object",
              "properties": {
                "id": { "type": "integer" },
                "tags": {
                  "type": "array",
                  "items": { "type": "string" }
                }
              },
              "required": ["id", "tags"]
            }
          }
        },
        "required": ["results"]
      }
    }
  },
  "messages": [
    {
      "role": "system",
      "content": "Klasyfikuj tekst do kategorii: IT, transport, edukacja, medycyna, praca z ludźmi, praca z pojazdami, praca fizyczna."
    },
    {
      "role": "user",
      "content": "Treat each item on the list as a single text. DO NOT divide the text into sentences. Some sentences may belong to more than one category. Zdania:\\n%s"
    }
  ]
}
""".formatted(sentences.toString().replace("\"", "\\\\\""));

            IO.println(json);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.openai.com/v1/chat/completions"))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        System.out.println("Tekst:");
        System.out.println("Odpowiedź:");
        System.out.println(response.body());
        System.out.println("--------------");
        ObjectMapper mapper = new ObjectMapper();


        JsonNode root = mapper.readTree(response.body());

        String content = root
                .path("choices")
                .get(0)
                .path("message")
                .path("content")
                .asText();

        JsonResponseDTO dto = mapper.readValue(content, JsonResponseDTO.class);

        for(Item item : dto.results){
            System.out.println(item.id + " -> " + item.tags);
        }

        PeopleDTO peopleDTO = new PeopleDTO("0b3cd2aa-f0f2-49d6-8ea0-73b628352717","people", new ArrayList<>());
        int i = 0;
        for(Person p : people) {
            AnswerPerson answerPerson = new AnswerPerson(p, dto.results.get(i++).tags);
            if (answerPerson.getTags().contains("transport")) {
                peopleDTO.answer().add(answerPerson);
            }
        }

        IO.println(mapper.writeValueAsString(peopleDTO));

        HttpClient client1 = HttpClient.newHttpClient();
        String json1 = mapper.writeValueAsString(peopleDTO);

        HttpRequest request1 = HttpRequest.newBuilder()
                .uri(URI.create("https://hub.ag3nts.org/verify"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json1))
                .build();

        HttpResponse<String> response1 =
                client1.send(request1, HttpResponse.BodyHandlers.ofString());

        System.out.println("ODPOWIEDZ Z TESTU");
        System.out.println(response1.body());*/

    }
}
