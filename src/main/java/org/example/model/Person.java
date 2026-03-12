package org.example.model;

public class Person extends ApiKey {
    private String name;
    private String surname;

    public Person(String name, String surname, String apikey) {
        super(apikey);
        this.name = name;
        this.surname = surname;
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
}
