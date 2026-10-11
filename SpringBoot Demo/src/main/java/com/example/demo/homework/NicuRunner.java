package com.example.demo.homework;

import com.example.demo.Interfaces.DataBasics;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

@Component
@Profile("nicu")
@ConditionalOnExpression("'${app.format}'.equals('txt')")
public class NicuRunner implements DataBasics {
    private final AppProperties properties;
    private final List<String> fileInformation = new ArrayList<>();

    private final String fullFileName;

    public NicuRunner(AppProperties properties){
        this.properties = properties;

        fullFileName = properties.getName() + "." + properties.getFormat();

        readFile();
    }

    private void readFile(){
        try{
            // This has to be done with InputStreamReader because it can after call a new ClassPathResource, that locates the file in the main/resources where it is
            // Using a simple FileReader will result in FileNotFound exception
            BufferedReader br = new BufferedReader(new InputStreamReader(new ClassPathResource(fullFileName).getInputStream()));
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

