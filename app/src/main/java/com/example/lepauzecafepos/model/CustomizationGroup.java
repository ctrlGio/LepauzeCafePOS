package com.example.lepauzecafepos.model;

import java.util.ArrayList;
import java.util.List;

public class CustomizationGroup {
    private String id;
    private String name;
    private List<CustomizationOption> options = new ArrayList<>();

    public CustomizationGroup() {
    }

    public CustomizationGroup(String id, String name, List<CustomizationOption> options) {
        this.id = id;
        this.name = name;
        if (options != null) {
            this.options = options;
        }
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<CustomizationOption> getOptions() {
        return options;
    }

    public void setOptions(List<CustomizationOption> options) {
        this.options = options != null ? options : new ArrayList<>();
    }
}
