package com.indus.bunksafenavigator.model;

public class SubjectDependency {

    private String fromSubject;
    private String toSubject;

    public SubjectDependency(String fromSubject, String toSubject) {
        this.fromSubject = fromSubject;
        this.toSubject = toSubject;
    }

    public String getFromSubject() {
        return fromSubject;
    }

    public void setFromSubject(String fromSubject) {
        this.fromSubject = fromSubject;
    }

    public String getToSubject() {
        return toSubject;
    }

    public void setToSubject(String toSubject) {
        this.toSubject = toSubject;
    }

    public SubjectDependency copy() {
        return new SubjectDependency(fromSubject, toSubject);
    }
}
