package org.example;

import com.fasterxml.jackson.databind.deser.std.StringArrayDeserializer;
import com.opencsv.CSVReader;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;

public class CsvLoader {

    public static boolean isMaleBetween20And40(String gender, String date, String City) {

        if (!"M".equals(gender)) {
            return false;
        }

        if (!"Grudziądz".equals(City)) {
           return false;
        }

        LocalDate birthDate = LocalDate.parse(date);

        if (birthDate.getYear() == 1985) {
            return false;
        }

        LocalDate startOfYear = LocalDate.of(2026, 1, 1);
        LocalDate endOfYear = LocalDate.of(2026, 12, 31);

        int ageAtStart = Period.between(birthDate, startOfYear).getYears();
        int ageAtEnd = Period.between(birthDate, endOfYear).getYears();

        return ageAtStart <= 40 && ageAtEnd >= 20;
    }

    public static List<Person> loadPeople(String fileName) {

        List<Person> people = new ArrayList<>();

        try (
                InputStream is = CsvLoader.class
                        .getClassLoader()
                        .getResourceAsStream(fileName);

                CSVReader reader = new CSVReader(new InputStreamReader(is))
        ) {

            String[] line;

            reader.readNext();

            while ((line = reader.readNext()) != null) {


                if (isMaleBetween20And40(line[2], line[3], line[4])) {
                    Person person = new Person(
                            line[0],
                            line[1],
                            line[2],
                            line[3],
                            line[4],
                            line[5],
                            line[6]
                    );
                    people.add(person);
                }



               // IO.println(aa);

            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return people;
    }
}