package com.miaratech.erp.ui;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;

public class MainViewModel {
    private final IntegerProperty employees = new SimpleIntegerProperty(0);
    private final IntegerProperty projects = new SimpleIntegerProperty(0);

    public IntegerProperty employeesProperty() { return employees; }
    public IntegerProperty projectsProperty() { return projects; }
}
