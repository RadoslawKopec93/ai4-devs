package org.example;

import java.util.ArrayList;

public record PeopleDTO(String apikey, String task, ArrayList<AnswerPerson> answer) {
}
