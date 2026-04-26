package com.indus.bunksafenavigator.model;

import java.util.UUID;

public class SyllabusTopic {

    private String id;
    private String subjectName;
    private String unitName;
    private String topicName;

    public SyllabusTopic(String subjectName, String unitName, String topicName) {
        this(UUID.randomUUID().toString(), subjectName, unitName, topicName);
    }

    public SyllabusTopic(String id, String subjectName, String unitName, String topicName) {
        this.id = id;
        this.subjectName = subjectName;
        this.unitName = unitName;
        this.topicName = topicName;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    public String getUnitName() {
        return unitName;
    }

    public void setUnitName(String unitName) {
        this.unitName = unitName;
    }

    public String getTopicName() {
        return topicName;
    }

    public void setTopicName(String topicName) {
        this.topicName = topicName;
    }

    public SyllabusTopic copy() {
        return new SyllabusTopic(id, subjectName, unitName, topicName);
    }
}
