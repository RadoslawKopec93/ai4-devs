package org.example;

import java.time.LocalDate;
import java.util.List;

public class AnswerPerson {

    private String name;
    private String surname;
    private String gender;
    private int born;
    private String city;
    private List<String> tags;

    public AnswerPerson() {
    }

    public AnswerPerson(String name, String surname, String gender, int born, String city, List<String> tags) {
        this.name = name;
        this.surname = surname;
        this.gender = gender;
        this.born = born;
        this.city = city;
        this.tags = tags;
    }

    public AnswerPerson(Person p, List<String> tags) {
        this.name = p.getName();
        this.surname = p.getSurname();
        this.gender = p.getGender();
        this.born = LocalDate.parse(p.getBirthDate()).getYear();
        this.city = p.getBirthPlace();
        this.tags = tags;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSurname() {
        return surname;
    }

    public void setSurname(String surname) {
        this.surname = surname;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public int getBorn() {
        return born;
    }

    public void setBorn(int born) {
        this.born = born;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    @Override
    public String toString() {
        return name + " " + surname + " " + gender + " " + born + " " + city + " " + tags;
    }
}