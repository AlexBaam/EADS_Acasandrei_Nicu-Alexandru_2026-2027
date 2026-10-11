package com.example.demo.homework;

import Interfaces.DataBasics;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

@Profile("dev")
@ConditionalOnExpression("'${app.format}'.equals('csv')")
public class DevRunner implements DataBasics {
    private final AppProperties properties;
    private final List<String> fileInformation = new ArrayList<>();

    private String fullFileName;

    public DevRunner(AppProperties properties){
        this.properties = properties;

        fullFileName = properties.getName() + "." + properties.getFormat();

        readFile();
    }

    private void readFile(){
        try{
            BufferedReader br = new BufferedReader(new FileReader(fullFileName));
            String line;

            while((line = br.readLine()) != null){
                System.out.println(line);
                fileInformation.add(line);
            }
        } catch (Exception e){
            fileInformation.add("Error loading the file: " + e.getMessage());
        }
    }

    @Override
    public List<String> getInfo() {
        return fileInformation;
    }

    @Override
    public String getFileName() {
        return properties.getName();
    }

    @Override
    public String getFormat() {
        return properties.getFormat();
    }

    @Override
    public int getNumberOfLines() {
        return fileInformation.size();
    }
}
