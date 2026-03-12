package org.example;

public class Person {

    private String name;
    private String surname;
    private String gender;
    private String birthDate;
    private String birthPlace;
    private String birthCountry;
    private String job;

    public Person() {}

    public Person(String name, String surname, String gender,
                  String birthDate, String birthPlace,
                  String birthCountry, String job) {
        this.name = name;
        this.surname = surname;
        this.gender = gender;
        this.birthDate = birthDate;
        this.birthPlace = birthPlace;
        this.birthCountry = birthCountry;
        this.job = job;
    }

    public String getName() { return name; }
    public String getSurname() { return surname; }
    public String getGender() { return gender; }
    public String getBirthDate() { return birthDate; }
    public String getBirthPlace() { return birthPlace; }
    public String getBirthCountry() { return birthCountry; }
    public String getJob() { return job; }

    @Override
    public String toString() {
        return name + " " + surname + " " + birthDate + " " + job;
    }
}
